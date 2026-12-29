package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence;

import com.qaplatform.aiscenario.domain.model.AppUser;
import com.qaplatform.aiscenario.domain.model.AuthProviderType;
import com.qaplatform.aiscenario.domain.model.BillingCurrency;
import com.qaplatform.aiscenario.domain.model.PaymentStatus;
import com.qaplatform.aiscenario.domain.model.PaymentTransaction;
import com.qaplatform.aiscenario.domain.port.out.PaymentTransactionRepositoryPort;
import com.qaplatform.aiscenario.domain.port.out.UserRepositoryPort;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.AppUserEntity;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.PaymentTransactionEntity;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository.SpringDataAppUserRepository;
import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository.SpringDataPaymentTransactionRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AuthAndBillingPersistenceAdapter implements UserRepositoryPort, PaymentTransactionRepositoryPort {

    private final SpringDataAppUserRepository userRepo;
    private final SpringDataPaymentTransactionRepository paymentRepo;

    public AuthAndBillingPersistenceAdapter(
            SpringDataAppUserRepository userRepo,
            SpringDataPaymentTransactionRepository paymentRepo) {
        this.userRepo = userRepo;
        this.paymentRepo = paymentRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AppUser> findByEmail(String email) {
        return userRepo.findByEmailIgnoreCase(email).map(this::toUserDomain);
    }

    @Override
    @Transactional
    public AppUser save(AppUser user) {
        AppUserEntity e = new AppUserEntity();
        e.setId(user.id());
        e.setEmail(user.email());
        e.setPasswordHash(user.passwordHash());
        e.setFullName(user.fullName());
        e.setAuthProvider(user.authProvider().name());
        e.setGoogleSub(user.googleSub());
        e.setCountryCode(user.countryCode());
        e.setPreferredCurrency(user.preferredCurrency());
        e.setCreatedAt(user.createdAt());
        return toUserDomain(userRepo.save(e));
    }

    @Override
    @Transactional
    public PaymentTransaction save(PaymentTransaction tx) {
        PaymentTransactionEntity e = new PaymentTransactionEntity();
        e.setId(tx.id());
        e.setUserId(tx.userId());
        e.setProjectId(tx.projectId());
        e.setCampaignId(tx.campaignId());
        e.setStepCount(tx.stepCount());
        e.setUsedPlatformFallbackKey(tx.usedPlatformFallbackKey());
        e.setStepsCostEur(tx.stepsCostEur());
        e.setAiTokenCostEur(tx.aiTokenCostEur());
        e.setCurrency(tx.currency().name());
        e.setExchangeRate(tx.exchangeRate());
        e.setTotalAmount(tx.totalAmount());
        e.setStatus(tx.status().name());
        e.setCardLast4(tx.cardLast4());
        e.setCreatedAt(tx.createdAt());
        return toTxDomain(paymentRepo.save(e));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PaymentTransaction> findById(UUID id) {
        return paymentRepo.findById(id).map(this::toTxDomain);
    }

    private AppUser toUserDomain(AppUserEntity e) {
        return new AppUser(
                e.getId(), e.getEmail(), e.getPasswordHash(), e.getFullName(),
                AuthProviderType.valueOf(e.getAuthProvider()), e.getGoogleSub(),
                e.getCountryCode(), e.getPreferredCurrency(), e.getCreatedAt());
    }

    private PaymentTransaction toTxDomain(PaymentTransactionEntity e) {
        return new PaymentTransaction(
                e.getId(), e.getUserId(), e.getProjectId(), e.getCampaignId(),
                e.getStepCount(), e.isUsedPlatformFallbackKey(),
                e.getStepsCostEur(), e.getAiTokenCostEur(),
                BillingCurrency.valueOf(e.getCurrency()), e.getExchangeRate(),
                e.getTotalAmount(), PaymentStatus.valueOf(e.getStatus()),
                e.getCardLast4(), e.getCreatedAt());
    }
}
