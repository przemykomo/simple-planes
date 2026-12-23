package xyz.przemyk.simpleplanes.misc;

import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class EnergyStorageWithSet extends SimpleEnergyHandler {
    private Runnable onChange;

    public EnergyStorageWithSet(int capacity) {
        super(capacity);
    }

    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    public int receiveEnergy(int maxReceive, boolean simulate) {
        try (Transaction transaction = Transaction.openRoot()) {
            int received = insert(maxReceive, transaction);
            if (!simulate) {
                transaction.commit();
            }
            return received;
        }
    }

    public int extractEnergy(int maxExtract, boolean simulate) {
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = extract(maxExtract, transaction);
            if (!simulate) {
                transaction.commit();
            }
            return extracted;
        }
    }

    public int getEnergyStored() {
        return getAmountAsInt();
    }

    public void setEnergy(int energy) {
        set(Math.max(0, Math.min(energy, getCapacityAsInt())));
    }

    @Override
    protected void onEnergyChanged(int previousAmount) {
        if (onChange != null) {
            onChange.run();
        }
    }
}
