package com.example.Kiemtra1.config;

import com.example.Kiemtra1.model.Category;
import com.example.Kiemtra1.model.Product;
import com.example.Kiemtra1.repository.CategoryRepository;
import com.example.Kiemtra1.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() > 0 || productRepository.count() > 0) {
                return;
            }

            Category laptop = categoryRepository.save(new Category("Laptop"));
            Category phone = categoryRepository.save(new Category("Phone"));
            Category accessory = categoryRepository.save(new Category("Accessory"));

            List<Product> products = List.of(
                    new Product("Lenovo ThinkPad T15 15.6\" Laptop Intel Core i7-106...", "Laptop hieu nang cao cho doanh nghiep", new BigDecimal("27000.00"), "lenovo_t15.jpg", laptop),
                    new Product("iPhone 16 Pro Max 1TB", "Dien thoai cao cap cua Apple", new BigDecimal("41990.00"), "iphone16promax.jpg", phone),
                    new Product("Chuot Logitech MX Master 3", "Chuot khong day cao cap", new BigDecimal("2500.00"), "logitech_mx3.jpg", accessory),
                    new Product("Samsung Galaxy S25 Ultra", "Dien thoai flagship cua Samsung", new BigDecimal("38990.00"), "galaxy_s25_ultra.jpg", phone),
                    new Product("Dell XPS 15", "Laptop cao cap cho lap trinh vien", new BigDecimal("32000.00"), "dell_xps15.jpg", laptop),
                    new Product("MacBook Pro 14 M3", "Laptop cao cap cua Apple danh cho lap trinh vien", new BigDecimal("45000.00"), "macbook_pro14.jpg", laptop),
                    new Product("Asus ROG Strix G18", "Laptop gaming hieu nang manh me", new BigDecimal("38000.00"), "asus_rog_g18.jpg", laptop),
                    new Product("Xiaomi Redmi Note 14", "Dien thoai tam trung gia re", new BigDecimal("12000.00"), "redmi_note14.jpg", phone),
                    new Product("Sony WH-1000XM5", "Tai nghe chong on cao cap", new BigDecimal("8000.00"), "sony_xm5.jpg", accessory),
                    new Product("Apple iPad Pro 12.9", "May tinh bang cao cap cua Apple", new BigDecimal("35000.00"), "ipad_pro12.jpg", phone)
            );

            productRepository.saveAll(products);
        };
    }
}
