package entities; // Файл лежит в пакете entities

import enums.AdChannel;
import enums.MobilityState;
import exceptions.InvalidFeeException;
import records.AdCampaign;
import interfaces.Treatable;
import records.TurnResult;
import world.WorldState;

import java.util.Objects;

public class DoctorSpritz extends CharacterEntity {
    private int treatmentFee;
    private int queueCount;
    private boolean phoneActive;

    public DoctorSpritz(String name, int health, int coins, int treatmentFee) {
        super(name, health, coins, MobilityState.CAN_WALK);
        this.treatmentFee = treatmentFee;
        this.queueCount = 0;
        this.phoneActive = true;
    }

    @Override
    public TurnResult act(WorldState world) {
        return act(world, 1);
    }

    // 1: общая очередь 2: запись (не более четырёх пациентов) 3: VIP-приём
    public TurnResult act(WorldState world, int service) {
        int earned = 0;
        int healed = 0;
        int waiting = 0;

        for (LunarShorty shorty : world.getResidents()) {
            boolean canPay = shorty.getCoins() >= treatmentFee;
            boolean needsTreatment = shorty.getHealth() < 80;
            boolean canWalk = shorty.getMobility() == MobilityState.CAN_WALK;
            boolean vip = service != 3 || shorty.getCoins() >= treatmentFee + 10;

            if (canWalk && needsTreatment && canPay && vip) {
                if (service != 2 || healed < 4) {
                    treatPatient(shorty);
                    earned += treatmentFee;
                    healed++;
                } else {
                    waiting++;
                }
            } else if (canWalk && needsTreatment && canPay) {
                waiting++;
            }
        }

        queueCount = waiting;
        String text = healed > 0 ? "Доктор Шприц принял " + healed + " пациентов, заработал " + earned + " монет; в очереди осталось \n" + waiting + "." : "В клинике пока нет пациентов, подходящих под условия приёма. \nВ очереди: " + waiting + ".";
        return new TurnResult(text);
    }

    public void setTreatmentFee(int fee) throws InvalidFeeException {
        if (fee < 0 || fee > 100) {
            throw new InvalidFeeException(fee, "Цена лечения должна быть от 0 до 100 монет");
        }
        this.treatmentFee = fee;
    }

    public AdCampaign publishPhotoAndAddress(String caption, AdChannel channel, WorldState world) {
        AdCampaign campaign = new AdCampaign(caption, channel, 8, false);
        world.changeReputation(2);
        return campaign;
    }

    public void treatPatient(LunarShorty patient) {
        Treatable treatablePatient = patient;
        treatablePatient.receiveTreatment(treatmentFee);
        this.changeCoins(treatmentFee);
    }

    public int handlePhoneCalls(WorldState world, boolean homeVisit) {
        if (!phoneActive) return 0;
        int callsHandled = 0;
        for (LunarShorty shorty : world.getResidents()) {
            if (shorty.getMobility() == MobilityState.BEDRIDDEN_CALLING) {
                if (homeVisit && shorty.getCoins() >= treatmentFee) {
                    treatPatient(shorty);
                } else {
                    shorty.changeHealth(10);
                }
                callsHandled++;
            }
        }
        return callsHandled;
    }

    public int getTreatmentFee() {
        return treatmentFee;
    }

    public int getQueueCount() {
        return queueCount;
    }

    public boolean isPhoneActive() {
        return phoneActive;
    }

    public void setPhoneActive(boolean phoneActive) {
        this.phoneActive = phoneActive;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DoctorSpritz that)) return false;
        return treatmentFee == that.treatmentFee
                && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, treatmentFee);
    }

    @Override
    public String toString() {
        return "DoctorSpritz{name='" + name + "', fee=" + treatmentFee
                + ", coins=" + coins + ", queue=" + queueCount + "}";
    }
}