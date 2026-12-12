package vn.iotstar.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.CloudinaryUploadResult;
import vn.iotstar.service.CloudinaryService;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudinaryService {

    private static final String PRODUCT_FOLDER = "shop/products";

    private final Cloudinary cloudinary;

    @Override
    public CloudinaryUploadResult upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn tệp ảnh hợp lệ.");
        }
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", PRODUCT_FOLDER, "resource_type", "image")
            );
            String secureUrl = (String) result.get("secure_url");
            String publicId = (String) result.get("public_id");
            if (secureUrl == null || secureUrl.isBlank()) {
                throw new RuntimeException("Cloudinary không trả về đường dẫn ảnh.");
            }
            return new CloudinaryUploadResult(secureUrl, publicId);
        } catch (Exception e) {
            log.error("Lỗi upload ảnh lên Cloudinary", e);
            throw new RuntimeException("Không thể tải ảnh lên Cloudinary (vui lòng kiểm tra cấu hình hoặc thử lại): " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception e) {
            log.warn("Không thể xóa ảnh cũ trên Cloudinary (publicId={}): {}", publicId, e.getMessage());
        }
    }
}
