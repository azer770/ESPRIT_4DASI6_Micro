package com.vendo.reclamation_service.category;

import com.vendo.reclamation_service.exception.ConflictException;
import com.vendo.reclamation_service.exception.ResourceNotFoundException;
import com.vendo.reclamation_service.reclamation.Priority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReclamationCategoryService {

    private final ReclamationCategoryRepository repository;

    public ReclamationCategoryService(ReclamationCategoryRepository repository) {
        this.repository = repository;
    }

    public ReclamationCategoryResponse create(ReclamationCategoryRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("A reclamation category already exists with name: " + name);
        }
        ReclamationCategory entity = ReclamationCategoryMapper.toEntity(request);
        return ReclamationCategoryMapper.toResponse(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<ReclamationCategoryResponse> findAll() {
        return repository.findAll().stream()
                .map(ReclamationCategoryMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReclamationCategoryResponse> findActive() {
        return repository.findByActiveTrue().stream()
                .map(ReclamationCategoryMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReclamationCategoryResponse findById(Long id) {
        return repository.findById(id)
                .map(ReclamationCategoryMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("ReclamationCategory not found with id: " + id));
    }

    public ReclamationCategoryResponse update(Long id, ReclamationCategoryRequest request) {
        ReclamationCategory existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReclamationCategory not found with id: " + id));

        String newName = request.name().trim();
        if (!existing.getName().equalsIgnoreCase(newName) && repository.existsByNameIgnoreCase(newName)) {
            throw new ConflictException("A reclamation category already exists with name: " + newName);
        }

        existing.setName(newName);
        existing.setDescription(request.description());
        existing.setDefaultPriority(request.defaultPriority() != null ? request.defaultPriority() : Priority.MEDIUM);
        if (request.slaHours() != null) {
            existing.setSlaHours(request.slaHours());
        }
        if (request.active() != null) {
            existing.setActive(request.active());
        }
        return ReclamationCategoryMapper.toResponse(repository.save(existing));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("ReclamationCategory not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
