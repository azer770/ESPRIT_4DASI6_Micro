package com.vendo.fidelite_service.loyaltylevel;

import com.vendo.fidelite_service.exception.ConflictException;
import com.vendo.fidelite_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LoyaltyLevelService {

    private final LoyaltyLevelRepository repository;

    public LoyaltyLevelService(LoyaltyLevelRepository repository) {
        this.repository = repository;
    }

    public LoyaltyLevelResponse create(LoyaltyLevelRequest request) {
        if (repository.existsByName(request.name())) {
            throw new ConflictException("A loyalty level with name '" + request.name() + "' already exists.");
        }
        LoyaltyLevel entity = LoyaltyLevelMapper.toEntity(request);
        return LoyaltyLevelMapper.toResponse(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<LoyaltyLevelResponse> findAll() {
        return repository.findAll().stream()
                .map(LoyaltyLevelMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LoyaltyLevelResponse findById(Long id) {
        return repository.findById(id)
                .map(LoyaltyLevelMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyLevel not found with id: " + id));
    }

    public LoyaltyLevelResponse update(Long id, LoyaltyLevelRequest request) {
        LoyaltyLevel existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyLevel not found with id: " + id));

        if (!existing.getName().equals(request.name()) && repository.existsByName(request.name())) {
            throw new ConflictException("A loyalty level with name '" + request.name() + "' already exists.");
        }

        existing.setName(request.name());
        existing.setMinPoints(request.minPoints());
        existing.setMaxPoints(request.maxPoints());
        existing.setRewardRate(request.rewardRate());
        return LoyaltyLevelMapper.toResponse(repository.save(existing));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("LoyaltyLevel not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
