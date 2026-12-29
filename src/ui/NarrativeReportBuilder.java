package ui;

import records.StoryLog;
import entities.CityAsset;
import entities.FactoryAsset;
import world.WorldState;

public class NarrativeReportBuilder {
    public String build(WorldState world, StoryLog log) {
        StringBuilder story = new StringBuilder();
        story.append("================ ЛУННЫЙ ХАЙП: ИСТОРИЯ ВАШЕГО ПРОХОЖДЕНИЯ ================\n");
        story.append("На Холерной улице выдалось утро, которое никто не собирался забывать. Всё началось с фотографии доктора Шприца в газете, а закончилось событиями, о которых ещё долго спорили на каждом лунном перекрёстке.\n\n");
        for (String scene : log.scenes()) story.append(scene).append("\n\n");
        story.append("К вечеру город уже было не узнать. Популярность клиники, доверие жителей и паника изменились настолько, что даже редактор газеты отложил перо и решил сначала узнать, чем всё закончится.\n\n");
        story.append("ИТОГИ ДНЯ\n");
        story.append("Репутация Шприца: ").append(world.getReputation()).append("/100; доверие жителей: ").append(world.getTrust()).append("/100; паника: ").append(world.getPanic()).append("/100.\n");
        story.append("Деньги доктора: ").append(world.getDoctor().getCoins()).append(" монет; влияние конкурента: ").append(world.getCompetitorInfluence()).append("/100; уровень хаоса: ").append(world.getChaos()).append("/100.\n");
        story.append("Время завершения истории: ").append(world.getTimeOfDay().getDisplayName()).append("; очередь в клинике: ").append(world.getDoctor().getQueueCount()).append("; телефон работает: ").append(world.getDoctor().isPhoneActive()).append(".\n");
        story.append("Редактор газеты «").append(world.getEditor().getNewspaperName()).append("», доверие редактора: ").append(world.getEditor().getTrustLevel()).append("/100.\n");
        story.append("Незнайка сейчас ").append(world.getNeznaika().isOnPorch() ? "у клиники" : "внутри клиники").append("; риск сплетен: ").append(world.getNeznaika().getGossipRisk()).append("/100.\n");
        story.append("Расклейщик: ").append(world.getPosterBoy().getPostersGlued()).append(" плакатов; нанят Шприцем: ").append(world.getPosterBoy().isHiredBySpritz()).append(".\n");
        story.append("Конкурент: влияние ").append(world.getRivalDoctor().getInfluence()).append("/100, переманено пациентов: ").append(world.getRivalDoctor().getPatientsStolen()).append(".\n");
        int purchaseCount = 0;
        int skeptics = 0;
        for (var resident : world.getResidents()) {
            purchaseCount += resident.getPurchasedItemsSnapshot().size();
            if (resident.isSkeptic()) skeptics++;
        }
        story.append("Покупки жителей: ").append(purchaseCount).append("; скептиков в городе: ").append(skeptics).append(".\n");
        for (CityAsset asset : world.getAssets()) {
            story.append(asset.getTitle()).append(" (популярность ").append(asset.getPopularity()).append("): ");
            if (asset instanceof FactoryAsset factory) {
                story.append(factory.getProductName()).append(", выручка ").append(factory.getRevenue())
                        .append(" монет, вызывает простуду: ").append(factory.isCausesCold());
            }
            story.append(".\n");
        }
        story.append("\n");
        story.append("ФИНАЛ: ").append(log.endingTitle()).append("\n").append(log.endingText()).append("\n");
        return story.toString();
    }
}
