package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.CloudinaryUploadResult;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.ProductMapper;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.CloudinaryService;
import vn.iotstar.service.ProductService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductMapper productMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> search(String keyword, Pageable pageable) {
        return productRepository.search(keyword, pageable).map(productMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID: " + id));
        return productMapper.toDTO(product);
    }

    @Override
    @Transactional
    public ProductDTO create(ProductDTO dto, Long userId) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng ID: " + userId));

        Product product = productMapper.toEntity(dto);
        product.setUser(owner);
        product.setCreatedAt(LocalDateTime.now());

        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            CloudinaryUploadResult upload = cloudinaryService.upload(dto.getImage());
            product.setImageUrl(upload.url() + "|" + upload.publicId());
        }

        return productMapper.toDTO(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductDTO update(Long id, ProductDTO dto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID: " + id));

        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());

        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            deleteCloudinaryImageIfPresent(existing.getImageUrl());
            CloudinaryUploadResult upload = cloudinaryService.upload(dto.getImage());
            existing.setImageUrl(upload.url() + "|" + upload.publicId());
        }

        return productMapper.toDTO(productRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID: " + id));
        deleteCloudinaryImageIfPresent(existing.getImageUrl());
        productRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public long countProducts() {
        return productRepository.count();
    }

    private void deleteCloudinaryImageIfPresent(String storedImageUrl) {
        if (storedImageUrl != null && storedImageUrl.contains("|")) {
            String publicId = storedImageUrl.substring(storedImageUrl.indexOf('|') + 1);
            cloudinaryService.delete(publicId);
        }
    }
}
