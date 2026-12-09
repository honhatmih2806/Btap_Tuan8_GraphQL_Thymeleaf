package vn.hcmute.web.controller.graphql;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import vn.hcmute.web.entity.Category;
import vn.hcmute.web.entity.Product;
import vn.hcmute.web.model.PageResponse;
import vn.hcmute.web.model.ProductInput;
import vn.hcmute.web.repository.CategoryRepository;
import vn.hcmute.web.repository.ProductRepository;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductGraphqlController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @QueryMapping
    public List<Product> productsSortedByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    @QueryMapping
    public ProductPageResponse products(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        int pageNum = page != null ? Math.max(page, 0) : 0;
        int pageSize = size != null && size > 0 ? size : 5;
        Pageable pageable = PageRequest.of(pageNum, pageSize, Sort.by(Sort.Direction.DESC, "id"));

        Page<Product> result = (keyword == null || keyword.isBlank())
                ? productRepository.findAll(pageable)
                : productRepository.findByTitleContainingIgnoreCase(keyword.trim(), pageable);

        return new ProductPageResponse(PageResponse.from(result));
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay Category voi id = " + input.getCategoryId()));
        Product product = new Product();
        mapInput(input, product, category);
        return productRepository.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay Product voi id = " + id));
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay Category voi id = " + input.getCategoryId()));
        mapInput(input, product, category);
        return productRepository.save(product);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }

    private void mapInput(ProductInput input, Product product, Category category) {
        product.setTitle(input.getTitle());
        product.setQuantity(input.getQuantity());
        product.setDescription(input.getDescription());
        product.setPrice(input.getPrice());
        product.setImages(input.getImages());
        product.setCategory(category);
    }

    public static class ProductPageResponse extends PageResponse<Product> {
        public ProductPageResponse(PageResponse<Product> p) {
            super(p.getContent(), p.getTotalPages(), p.getTotalElements(), p.getCurrentPage(), p.getSize());
        }
    }
}
