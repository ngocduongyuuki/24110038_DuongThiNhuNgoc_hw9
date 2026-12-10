package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.dto.ProductDTO;

public interface ProductService {

    Page<ProductDTO> search(String keyword, Pageable pageable);

    ProductDTO findById(Long id);

    ProductDTO create(ProductDTO dto, Long userId);

    ProductDTO update(Long id, ProductDTO dto);

    void delete(Long id);

    long countProducts();
}
