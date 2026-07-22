package com.smartfinance.service;

import com.smartfinance.dto.TransactionDtos.TransactionRequest;
import com.smartfinance.dto.TransactionDtos.TransactionResponse;
import com.smartfinance.entity.AuditAction;
import com.smartfinance.entity.Transaction;
import com.smartfinance.entity.TransactionType;
import com.smartfinance.entity.User;
import com.smartfinance.exception.ResourceNotFoundException;
import com.smartfinance.repository.TransactionRepository;
import com.smartfinance.util.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CurrentUserProvider currentUserProvider;
    private final AuditService auditService;

    public TransactionResponse create(TransactionRequest request) {

        User user = currentUserProvider.getCurrentUser();

        LocalDate transactionDate = request.date() != null
                ? request.date()
                : LocalDate.now();

        Transaction transaction = Transaction.builder()
                .type(request.type())
                .description(request.description())
                .category(request.category())
                .amount(request.amount())
                .date(transactionDate)
                .user(user)
                .build();

        Transaction saved = transactionRepository.save(transaction);

        auditService.record(AuditAction.TRANSACTION_CREATED, user.getId(), user.getEmail(),
                "Transação #%d criada: %s %s %s".formatted(
                        saved.getId(), saved.getType(), saved.getAmount(), saved.getCategory()));

        return toResponse(saved);
    }

    /**
     * Usado pelas Tools do Spring AI.
     * Caso a IA não informe data, utiliza a data atual.
     */
    public TransactionResponse registerIncome(
            BigDecimal amount,
            String category,
            String description,
            LocalDate date) {

        return create(new TransactionRequest(
                TransactionType.INCOME,
                description,
                category,
                amount,
                date != null ? date : LocalDate.now()));
    }

    /**
     * Usado pelas Tools do Spring AI.
     * Caso a IA não informe data, utiliza a data atual.
     */
    public TransactionResponse registerExpense(
            BigDecimal amount,
            String category,
            String description,
            LocalDate date) {

        return create(new TransactionRequest(
                TransactionType.EXPENSE,
                description,
                category,
                amount,
                date != null ? date : LocalDate.now()));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll() {

        Long userId = currentUserProvider.getCurrentUserId();

        return transactionRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransactionResponse findById(Long id) {

        Long userId = currentUserProvider.getCurrentUserId();

        Transaction transaction = transactionRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada: " + id));

        return toResponse(transaction);
    }

    public TransactionResponse update(Long id, TransactionRequest request) {

        Long userId = currentUserProvider.getCurrentUserId();

        Transaction transaction = transactionRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada: " + id));

        transaction.setType(request.type());
        transaction.setDescription(request.description());
        transaction.setCategory(request.category());
        transaction.setAmount(request.amount());

        if (request.date() != null) {
            transaction.setDate(request.date());
        }

        Transaction saved = transactionRepository.save(transaction);
        User currentUser = currentUserProvider.getCurrentUser();

        auditService.record(AuditAction.TRANSACTION_UPDATED, userId, currentUser.getEmail(),
                "Transação #%d atualizada".formatted(saved.getId()));

        return toResponse(saved);
    }

    public void delete(Long id) {

        Long userId = currentUserProvider.getCurrentUserId();

        Transaction transaction = transactionRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada: " + id));

        transactionRepository.delete(transaction);

        User currentUser = currentUserProvider.getCurrentUser();
        auditService.record(AuditAction.TRANSACTION_DELETED, userId, currentUser.getEmail(),
                "Transação #%d removida: %s".formatted(id, transaction.getDescription()));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findRecent() {

        Long userId = currentUserProvider.getCurrentUserId();

        return transactionRepository
                .findTop10ByUserIdOrderByDateDescCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TransactionResponse toResponse(Transaction t) {

        return new TransactionResponse(
                t.getId(),
                t.getType(),
                t.getDescription(),
                t.getCategory(),
                t.getAmount(),
                t.getDate()
        );
    }

}
