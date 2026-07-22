package com.caisseflow.app.ui.operations;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.caisseflow.app.data.local.entity.CurrencyEntity;
import com.caisseflow.app.data.local.entity.ExchangeRateEntity;
import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.repository.CurrencyRepository;
import com.caisseflow.app.data.repository.ExchangeRateRepository;
import com.caisseflow.app.data.repository.OperationRepository;
import com.caisseflow.app.domain.model.OperationStatus;
import com.caisseflow.app.domain.model.OperationType;
import com.caisseflow.app.domain.usecase.CurrencyConversionUseCase;
import com.caisseflow.app.util.AppExecutors;
import com.caisseflow.app.util.InputValidator;
import com.caisseflow.app.util.Result;

import java.math.BigDecimal;
import java.util.List;

public class OperationCreateViewModel extends ViewModel {

    private final OperationRepository operationRepository;
    private final CurrencyRepository currencyRepository;
    private final ExchangeRateRepository exchangeRateRepository;
    private final SessionManager sessionManager;
    private final AppExecutors executors;
    private final CurrencyConversionUseCase conversionUseCase = new CurrencyConversionUseCase();

    private final MutableLiveData<Result<OperationEntity>> submitResult = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> suggestedRate = new MutableLiveData<>();

    public OperationCreateViewModel(OperationRepository operationRepository, CurrencyRepository currencyRepository,
                                     ExchangeRateRepository exchangeRateRepository, SessionManager sessionManager,
                                     AppExecutors executors) {
        this.operationRepository = operationRepository;
        this.currencyRepository = currencyRepository;
        this.exchangeRateRepository = exchangeRateRepository;
        this.sessionManager = sessionManager;
        this.executors = executors;
    }

    public boolean canCreateOperation() {
        return sessionManager.getUserRole() != null && sessionManager.getUserRole().canCreateOperation();
    }

    public LiveData<List<CurrencyEntity>> observeCurrencies() {
        return currencyRepository.observeActiveCurrencies();
    }

    public LiveData<Result<OperationEntity>> getSubmitResult() {
        return submitResult;
    }

    public LiveData<BigDecimal> getSuggestedRate() {
        return suggestedRate;
    }

    public BigDecimal convert(BigDecimal amount, BigDecimal rate) {
        return conversionUseCase.convert(amount, rate);
    }

    public void lookupRate(String sourceCurrency, String targetCurrency) {
        if (sourceCurrency == null || targetCurrency == null || sourceCurrency.equals(targetCurrency)) {
            suggestedRate.setValue(null);
            return;
        }
        executors.diskIO().execute(() -> {
            ExchangeRateEntity rate = exchangeRateRepository.getRateSync(sourceCurrency, targetCurrency);
            suggestedRate.postValue(rate != null ? rate.getRate() : null);
        });
    }

    public void submit(OperationType type, BigDecimal amount, String sourceCurrency, String targetCurrency,
                        BigDecimal rate, BigDecimal commission, String clientName, String clientPhone, String notes) {

        if (type == null) {
            submitResult.setValue(Result.error("TYPE_REQUIRED"));
            return;
        }
        if (!InputValidator.isValidAmount(amount)) {
            submitResult.setValue(Result.error("AMOUNT_INVALID"));
            return;
        }
        if (!InputValidator.isNotBlank(sourceCurrency)) {
            submitResult.setValue(Result.error("CURRENCY_REQUIRED"));
            return;
        }
        boolean requiresTargetCurrency = type == OperationType.CHANGE || type == OperationType.TRANSFERT_RECEPTION;
        if (requiresTargetCurrency && (!InputValidator.isNotBlank(targetCurrency) || sourceCurrency.equals(targetCurrency))) {
            submitResult.setValue(Result.error("TARGET_CURRENCY_INVALID"));
            return;
        }
        if (!InputValidator.isNotBlank(clientName)) {
            submitResult.setValue(Result.error("CLIENT_REQUIRED"));
            return;
        }

        submitResult.setValue(Result.loading());
        String effectiveTargetCurrency = requiresTargetCurrency ? targetCurrency : sourceCurrency;

        executors.diskIO().execute(() -> {
            if (type.isOutflow()) {
                String balanceCurrency = type == OperationType.TRANSFERT_RECEPTION ? effectiveTargetCurrency : sourceCurrency;
                BigDecimal required = type == OperationType.TRANSFERT_RECEPTION && rate != null
                        ? amount.multiply(rate) : amount;
                if (!operationRepository.hasSufficientBalanceSync(balanceCurrency, required)) {
                    submitResult.postValue(Result.error("INSUFFICIENT_BALANCE"));
                    return;
                }
            }

            OperationEntity operation = new OperationEntity();
            operation.setType(type);
            operation.setAmount(amount);
            operation.setSourceCurrency(sourceCurrency);
            operation.setTargetCurrency(effectiveTargetCurrency);
            operation.setRateApplied(rate);
            operation.setCommission(commission != null ? commission : BigDecimal.ZERO);
            operation.setClientName(clientName.trim());
            operation.setClientPhone(clientPhone);
            operation.setNotes(notes);
            operation.setAgentId(sessionManager.getUserUid());
            operation.setAgentName(sessionManager.getUserName());
            operation.setStatus(OperationStatus.VALIDEE);

            operationRepository.createOperation(operation, new OperationRepository.OperationCallback() {
                @Override
                public void onSuccess(OperationEntity savedOperation) {
                    submitResult.postValue(Result.success(savedOperation));
                }

                @Override
                public void onError(String message) {
                    submitResult.postValue(Result.error(message));
                }
            });
        });
    }
}
