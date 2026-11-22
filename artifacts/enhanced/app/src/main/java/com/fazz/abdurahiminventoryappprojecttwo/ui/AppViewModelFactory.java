package com.fazz.abdurahiminventoryappprojecttwo.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.fazz.abdurahiminventoryappprojecttwo.AppContainer;

/**
 * Builds ViewModels with their dependencies from the {@link AppContainer}.
 */
final class AppViewModelFactory implements ViewModelProvider.Factory {

    private final AppContainer container;

    AppViewModelFactory(AppContainer container) {
        this.container = container;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(AuthViewModel.class)) {
            return (T) new AuthViewModel(
                    container.authService, container.sessionManager, container.backgroundExecutor);
        }
        if (modelClass.isAssignableFrom(InventoryViewModel.class)) {
            return (T) new InventoryViewModel(
                    container.inventoryRepository,
                    container.alertService,
                    container.alertPreferences,
                    container.sessionManager,
                    container.validator,
                    container.backgroundExecutor);
        }
        if (modelClass.isAssignableFrom(ReportsViewModel.class)) {
            return (T) new ReportsViewModel(
                    container.inventoryRepository,
                    container.sessionManager,
                    container.backgroundExecutor);
        }
        throw new IllegalArgumentException("Unknown ViewModel " + modelClass.getName());
    }
}
