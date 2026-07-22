package com.caisseflow.app.domain.model;

import com.caisseflow.app.R;

public enum OperationType {
    DEPOT(R.string.operation_type_deposit),
    RETRAIT(R.string.operation_type_withdrawal),
    CHANGE(R.string.operation_type_exchange),
    TRANSFERT_ENVOI(R.string.operation_type_transfer_send),
    TRANSFERT_RECEPTION(R.string.operation_type_transfer_receive);

    private final int labelResId;

    OperationType(int labelResId) {
        this.labelResId = labelResId;
    }

    public int getLabelResId() {
        return labelResId;
    }

    public boolean isOutflow() {
        return this == RETRAIT || this == TRANSFERT_RECEPTION;
    }

    public boolean isInflow() {
        return this == DEPOT || this == TRANSFERT_ENVOI;
    }
}
