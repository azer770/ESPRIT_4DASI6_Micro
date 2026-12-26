package com.vendo.fidelite_service.pointstransaction;

import com.vendo.fidelite_service.exception.ResourceNotFoundException;
import com.vendo.fidelite_service.loyaltyaccount.LoyaltyAccount;
import com.vendo.fidelite_service.loyaltyaccount.LoyaltyAccountRepository;
import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevel;
import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PointsTransactionService {

    private final PointsTransactionRepository transactionRepository;
    private final LoyaltyAccountRepository accountRepository;
    private final LoyaltyLevelRepository levelRepository;

    public PointsTransactionService(PointsTransactionRepository transactionRepository,
                                     LoyaltyAccountRepository accountRepository,
                                     LoyaltyLevelRepository levelRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.levelRepository = levelRepository;
    }

    public PointsTransactionResponse create(PointsTransactionRequest request) {
        LoyaltyAccount account = accountRepository.findById(request.accountId())
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount not found with id: " + request.accountId()));

        PointsTransaction tx = PointsTransactionMapper.toEntity(request, account);
        PointsTransaction saved = transactionRepository.save(tx);

        // Update account total points and level
        updateAccountPoints(account, request.type(), request.points());

        return PointsTransactionMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PointsTransactionResponse> findAll() {
        return transactionRepository.findAll().stream()
                .map(PointsTransactionMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PointsTransactionResponse findById(Long id) {
        return transactionRepository.findById(id)
                .map(PointsTransactionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("PointsTransaction not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<PointsTransactionResponse> findByAccountId(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new ResourceNotFoundException("LoyaltyAccount not found with id: " + accountId);
        }
        return transactionRepository.findByAccountId(accountId).stream()
                .map(PointsTransactionMapper::toResponse)
                .toList();
    }

    public void delete(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("PointsTransaction not found with id: " + id);
        }
        transactionRepository.deleteById(id);
    }

    // -------------------------------------------------------
    // After each transaction, recalculate account total points
    // and upgrade/downgrade level accordingly
    // -------------------------------------------------------
    private void updateAccountPoints(LoyaltyAccount account, TransactionType type, int points) {
        int current = account.getTotalPoints();
        int updated = switch (type) {
            case EARN -> current + points;
            case REDEEM, CANCEL -> Math.max(0, current - points);
        };
        account.setTotalPoints(updated);

        levelRepository.findByPoints(updated).ifPresent(account::setLevel);
        accountRepository.save(account);
    }
}
