package com.caisseflow.app.di;

import android.content.Context;

import com.caisseflow.app.data.local.AppDatabase;
import com.caisseflow.app.data.pref.SessionManager;
import com.caisseflow.app.data.remote.firebase.FirebaseAuthManager;
import com.caisseflow.app.data.repository.AuthRepository;
import com.caisseflow.app.data.repository.CashRegisterRepository;
import com.caisseflow.app.data.repository.CurrencyRepository;
import com.caisseflow.app.data.repository.ExchangeRateRepository;
import com.caisseflow.app.data.repository.OperationRepository;
import com.caisseflow.app.data.repository.UserDirectoryRepository;
import com.caisseflow.app.util.AppExecutors;

public class AppContainer {

    public final SessionManager sessionManager;
    public final AuthRepository authRepository;
    public final CurrencyRepository currencyRepository;
    public final ExchangeRateRepository exchangeRateRepository;
    public final OperationRepository operationRepository;
    public final CashRegisterRepository cashRegisterRepository;
    public final UserDirectoryRepository userDirectoryRepository;

    public AppContainer(Context appContext) {
        AppDatabase database = AppDatabase.getInstance(appContext);
        AppExecutors executors = AppExecutors.getInstance();

        this.sessionManager = new SessionManager(appContext);
        this.authRepository = new AuthRepository(
                new FirebaseAuthManager(), database.userDao(), sessionManager, executors);
        this.currencyRepository = new CurrencyRepository(database.currencyDao(), executors);
        this.exchangeRateRepository = new ExchangeRateRepository(database.exchangeRateDao(), executors);
        this.operationRepository = new OperationRepository(database, executors, appContext);
        this.cashRegisterRepository = new CashRegisterRepository(
                database.cashBalanceDao(), database.cashClosureDao(), executors, appContext);
        this.userDirectoryRepository = new UserDirectoryRepository();
    }
}
