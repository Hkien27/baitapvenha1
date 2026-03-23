package com.example.Kiemtra1.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service("productImageService")
public class ProductImageService {

    private static final String FALLBACK_IMAGE = "/images/product-placeholder.svg";

    private static final Map<String, String> IMAGE_BY_NAME = Map.ofEntries(
            Map.entry("Lenovo ThinkPad T15 15.6\" Laptop Intel Core i7-106...", "/images/products/catalog/lenovo_t15.svg"),
            Map.entry("iPhone 16 Pro Max 1TB", "/images/products/catalog/iphone16promax.svg"),
            Map.entry("Chuot Logitech MX Master 3", "/images/products/catalog/logitech_mx3.svg"),
            Map.entry("Samsung Galaxy S25 Ultra", "/images/products/catalog/galaxy_s25_ultra.svg"),
            Map.entry("Dell XPS 15", "/images/products/catalog/dell_xps15.svg"),
            Map.entry("MacBook Pro 14 M3", "/images/products/catalog/macbook_pro14.svg"),
            Map.entry("Asus ROG Strix G18", "/images/products/catalog/asus_rog_g18.svg"),
            Map.entry("Xiaomi Redmi Note 14", "/images/products/catalog/redmi_note14.svg"),
            Map.entry("Sony WH-1000XM5", "/images/products/catalog/sony_xm5.svg"),
            Map.entry("Apple iPad Pro 12.9", "/images/products/catalog/ipad_pro12.svg")
    );

    private static final Map<String, String> IMAGE_BY_FILE = Map.ofEntries(
            Map.entry("lenovo_t15.jpg", "/images/products/catalog/lenovo_t15.svg"),
            Map.entry("iphone16promax.jpg", "/images/products/catalog/iphone16promax.svg"),
            Map.entry("logitech_mx3.jpg", "/images/products/catalog/logitech_mx3.svg"),
            Map.entry("galaxy_s25_ultra.jpg", "/images/products/catalog/galaxy_s25_ultra.svg"),
            Map.entry("dell_xps15.jpg", "/images/products/catalog/dell_xps15.svg"),
            Map.entry("macbook_pro14.jpg", "/images/products/catalog/macbook_pro14.svg"),
            Map.entry("asus_rog_g18.jpg", "/images/products/catalog/asus_rog_g18.svg"),
            Map.entry("redmi_note14.jpg", "/images/products/catalog/redmi_note14.svg"),
            Map.entry("sony_xm5.jpg", "/images/products/catalog/sony_xm5.svg"),
            Map.entry("ipad_pro12.jpg", "/images/products/catalog/ipad_pro12.svg")
    );

    public String resolveImage(String productName, String currentImage) {
        if (productName != null) {
            String mappedByName = IMAGE_BY_NAME.get(productName);
            if (mappedByName != null) {
                return mappedByName;
            }
        }

        if (currentImage != null) {
            String mappedByFile = IMAGE_BY_FILE.get(currentImage);
            if (mappedByFile != null) {
                return mappedByFile;
            }
            if (currentImage.startsWith("/images/")) {
                return currentImage;
            }
        }

        return FALLBACK_IMAGE;
    }
}
