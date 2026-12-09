package vn.hcmute.web.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import vn.hcmute.web.entity.Category;
import vn.hcmute.web.entity.Product;
import vn.hcmute.web.repository.CategoryRepository;
import vn.hcmute.web.repository.ProductRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            Category c1 = categoryRepository.save(new Category(null, "Laptop", "https://cdn-icons-png.flaticon.com/512/428/428001.png", null));
            Category c2 = categoryRepository.save(new Category(null, "Smartphone", "https://cdn-icons-png.flaticon.com/512/644/644458.png", null));
            Category c3 = categoryRepository.save(new Category(null, "Phu kien", "https://cdn-icons-png.flaticon.com/512/2933/2933245.png", null));

            productRepository.saveAll(List.of(
                    new Product(null, "Cap sac USB-C 100W", 100, "Cap sac nhanh Type-C", 250000, "https://via.placeholder.com/150?text=USB-C", c3),
                    new Product(null, "Chuot Logitech MX Master 3S", 40, "Chuot khong day van phong", 2350000, "https://via.placeholder.com/150?text=Logitech", c3),
                    new Product(null, "Ban phim co Keychron K2", 30, "Ban phim co Bluetooth", 1950000, "https://via.placeholder.com/150?text=Keychron", c3),
                    new Product(null, "Samsung Galaxy S24", 20, "Dien thoai flagship 5G", 21500000, "https://via.placeholder.com/150?text=GalaxyS24", c2),
                    new Product(null, "iPhone 16 Pro", 15, "Apple iPhone 16 Pro 256GB", 28990000, "https://via.placeholder.com/150?text=iPhone16", c2),
                    new Product(null, "MacBook Air M3", 12, "Laptop Apple M3 13 inch", 27990000, "https://via.placeholder.com/150?text=MacBook", c1),
                    new Product(null, "Dell XPS 13", 8, "Laptop mong nhe cao cap", 32500000, "https://via.placeholder.com/150?text=DellXPS", c1)
            ));
        }
    }
}
