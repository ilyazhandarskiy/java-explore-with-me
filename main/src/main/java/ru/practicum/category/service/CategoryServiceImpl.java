package ru.practicum.category.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.category.dto.CategoryDto;
import ru.practicum.category.dto.NewCategoryDto;
import ru.practicum.category.mapper.CategoryMapper;
import ru.practicum.category.model.Category;
import ru.practicum.category.repository.CategoryRepository;
import ru.practicum.util.OffsetPageRequest;
import ru.practicum.exception.ConflictException;
import ru.practicum.exception.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.ASC, "id");

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryDto create(NewCategoryDto newCategoryDto) {
        if (categoryRepository.existsByName(newCategoryDto.getName())) {
            throw new ConflictException("Category with name=" + newCategoryDto.getName() + " already exists");
        }

        Category category = categoryRepository.save(categoryMapper.toEntity(newCategoryDto));
        return categoryMapper.toDto(category);
    }

    @Override
    @Transactional
    public CategoryDto update(Long catId, CategoryDto categoryDto) {
        Category category = findCategory(catId);

        if (categoryRepository.existsByNameAndIdNot(categoryDto.getName(), catId)) {
            throw new ConflictException("Category with name=" + categoryDto.getName() + " already exists");
        }

        category.setName(categoryDto.getName());
        return categoryMapper.toDto(category);
    }

    @Override
    @Transactional
    public void delete(Long catId) {
        Category category = findCategory(catId);
        categoryRepository.delete(category);
        categoryRepository.flush();
    }

    @Override
    public List<CategoryDto> getAll(int from, int size) {
        Pageable pageable = new OffsetPageRequest(from, size, DEFAULT_SORT);
        Page<Category> page = categoryRepository.findAll(pageable);

        return page.getContent().stream()
                .map(categoryMapper::toDto)
                .toList();
    }

    @Override
    public CategoryDto getById(Long catId) {
        return categoryMapper.toDto(findCategory(catId));
    }

    private Category findCategory(Long catId) {
        return categoryRepository.findById(catId)
                .orElseThrow(() -> new NotFoundException("Category with id=" + catId + " was not found"));
    }
}
