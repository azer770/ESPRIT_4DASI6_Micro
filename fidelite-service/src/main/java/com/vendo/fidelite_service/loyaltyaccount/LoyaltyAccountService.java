package com.vendo.fidelite_service.loyaltyaccount;

import com.vendo.fidelite_service.exception.ConflictException;
import com.vendo.fidelite_service.exception.ResourceNotFoundException;
import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevel;
import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LoyaltyAccountService {

    private final LoyaltyAccountRepository accountRepository;
    private final LoyaltyLevelRepository levelRepository;

    public LoyaltyAccountService(LoyaltyAccountRepository accountRepository,
                                  LoyaltyLevelRepository levelRepository) {
        this.accountRepository = accountRepository;
        this.levelRepository = levelRepository;
    }

    public LoyaltyAccountResponse create(LoyaltyAccountRequest request) {
        if (accountRepository.existsByCustomerId(request.customerId())) {
            throw new ConflictException("A loyalty account already exists for customerId: " + request.customerId());
        }
        LoyaltyLevel level = resolveLevel(request.levelId());
        LoyaltyAccount entity = LoyaltyAccountMapper.toEntity(request, level);
        return LoyaltyAccountMapper.toResponse(accountRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<LoyaltyAccountResponse> findAll() {
        return accountRepository.findAll().stream()
                .map(LoyaltyAccountMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LoyaltyAccountResponse findById(Long id) {
        return accountRepository.findById(id)
                .map(LoyaltyAccountMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public LoyaltyAccountResponse findByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId)
                .map(LoyaltyAccountMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount not found for customerId: " + customerId));
    }

    public LoyaltyAccountResponse update(Long id, LoyaltyAccountRequest request) {
        LoyaltyAccount existing = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount not found with id: " + id));

        if (!existing.getCustomerId().equals(request.customerId())
                && accountRepository.existsByCustomerId(request.customerId())) {
            throw new ConflictException("A loyalty account already exists for customerId: " + request.customerId());
        }

        LoyaltyLevel level = resolveLevel(request.levelId());
        existing.setCustomerId(request.customerId());
        existing.setTotalPoints(request.totalPoints());
        existing.setLevel(level);
        return LoyaltyAccountMapper.toResponse(accountRepository.save(existing));
    }

    public void delete(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new ResourceNotFoundException("LoyaltyAccount not found with id: " + id);
        }
        accountRepository.deleteById(id);
    }

    private LoyaltyLevel resolveLevel(Long levelId) {
        if (levelId == null) return null;
        return levelRepository.findById(levelId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyLevel not found with id: " + levelId));
    }
}
