package com.caisseflow.app.domain.model;

import com.caisseflow.app.R;

public enum UserRole {
    ADMINISTRATEUR(R.string.role_admin),
    SUPERVISEUR(R.string.role_supervisor),
    CHEF_AGENCE(R.string.role_branch_manager),
    AGENT_CAISSE(R.string.role_cash_agent),
    AGENT_TRANSFERT(R.string.role_transfer_agent),
    AUDITEUR(R.string.role_auditor),
    CONTROLEUR_INTERNE(R.string.role_internal_controller);

    private final int labelResId;

    UserRole(int labelResId) {
        this.labelResId = labelResId;
    }

    public int getLabelResId() {
        return labelResId;
    }

    public boolean canCreateOperation() {
        switch (this) {
            case ADMINISTRATEUR:
            case SUPERVISEUR:
            case CHEF_AGENCE:
            case AGENT_CAISSE:
            case AGENT_TRANSFERT:
            case CONTROLEUR_INTERNE:
                return true;
            case AUDITEUR:
            default:
                return false;
        }
    }

    public boolean canValidateOperation() {
        switch (this) {
            case ADMINISTRATEUR:
            case SUPERVISEUR:
            case CHEF_AGENCE:
            case CONTROLEUR_INTERNE:
                return true;
            default:
                return false;
        }
    }

    public boolean canManageSettings() {
        return this == ADMINISTRATEUR;
    }

    public boolean canViewFinancialData() {
        switch (this) {
            case ADMINISTRATEUR:
            case SUPERVISEUR:
            case CHEF_AGENCE:
            case AGENT_CAISSE:
            case AGENT_TRANSFERT:
            case AUDITEUR:
            case CONTROLEUR_INTERNE:
                return true;
            default:
                return false;
        }
    }

    public boolean isReadOnly() {
        return this == AUDITEUR;
    }
}
