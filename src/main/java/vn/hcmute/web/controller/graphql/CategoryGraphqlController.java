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
import vn.hcmute.web.model.CategoryInput;
import vn.hcmute.web.model.PageResponse;
import vn.hcmute.web.repository.CategoryRepository;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class CategoryGraphqlController {

    private final CategoryRepository categoryRepository;

    @QueryMapping
    public List<Category> allCategories() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @QueryMapping
    public CategoryPageResponse categories(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        int pageNum = page != null ? Math.max(page, 0) : 0;
        int pageSize = size != null && size > 0 ? size : 5;
        Pageable pageable = PageRequest.of(pageNum, pageSize, Sort.by(Sort.Direction.DESC, "id"));

        Page<Category> result = (keyword == null || keyword.isBlank())
                ? categoryRepository.findAll(pageable)
                : categoryRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);

        return new CategoryPageResponse(PageResponse.from(result));
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        Category category = new Category();
        category.setName(input.getName());
        category.setImages(input.getImages());
        return categoryRepository.save(category);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay Category voi id = " + id));
        category.setName(input.getName());
        category.setImages(input.getImages());
        return categoryRepository.save(category);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        if (!categoryRepository.existsById(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }

    public static class CategoryPageResponse extends PageResponse<Category> {
        public CategoryPageResponse(PageResponse<Category> p) {
            super(p.getContent(), p.getTotalPages(), p.getTotalElements(), p.getCurrentPage(), p.getSize());
        }
    }
}
