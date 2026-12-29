package engine;

import entities.*;
import enums.AdChannel;
import exceptions.AdCampaignException;
import exceptions.InvalidFeeException;
import records.AdCampaign;
import records.StoryLog;
import records.TurnResult;
import ui.ConsoleInputHandler;
import ui.NarrativeReportBuilder;
import world.WorldState;

import java.util.ArrayList;
import java.util.List;

public class StoryEngine {
    private final WorldState world;
    private final ConsoleInputHandler input;
    private final NarrativeReportBuilder reportBuilder;
    private final List<String> scenes = new ArrayList<>();

    public StoryEngine(WorldState world, ConsoleInputHandler input) {
        this(world, input, new NarrativeReportBuilder());
    }
    public StoryEngine(WorldState world, ConsoleInputHandler input, NarrativeReportBuilder reportBuilder) {
        this.world = world;
        this.input = input;
        this.reportBuilder = reportBuilder;
    }

    public void runStory() {
        System.out.println("========================================================");
        System.out.println("||          ЛУННЫЙ ХАЙП: ВСЕ ХОТЯТ К ШПРИЦУ            ||");
        System.out.println("||            История, а Вы — её режиссёр.             ||");
        System.out.println("========================================================");
        System.out.println(" ");
        scene1(); scene2(); scene3(); scene4(); scene5();
        String title = world.resolveEnding();
        String ending = endingText(title);
        System.out.println(reportBuilder.build(world, new StoryLog(scenes, title, ending)));
    }

    private void scene1() {
        header("СЦЕНА 1. РОЖДЕНИЕ ЛЕГЕНДЫ");
        System.out.println("В газете появляется фотография доктора Шприца. \nПод снимком — адрес клиники и громкий заголовок.");
        int headline = input.readChoice("Как представить доктора? 1 — «Лучший врач Луны»; 2 — «Звезда медицины»; 3 — «Доктор, которому нет равных»: ", 1, 3);
        int reaction = input.readChoice("Как реагируют жители? 1 — выстраиваются в очередь; 2 — паникуют и скупают лекарства; 3 — массово звонят в клинику: ", 1, 3);
        String[] headlines = {"«Лучший врач Луны: спасение уже рядом!\n»", "«Медицинская звезда лунного масштаба!\n»", "«Доктор Шприц: ему доверяют даже те, кто не доверяет врачам!\n»"};
        AdCampaign newspaperCampaign = world.getDoctor().publishPhotoAndAddress(
                headlines[headline - 1], AdChannel.NEWSPAPER_PHOTO, world);
        try {
            world.getEditor().printEdition(newspaperCampaign, world);
        } catch (AdCampaignException e) {
            System.out.println(e.getMessage());
            world.changeTrust(-5);
        }
        world.changeTrust(headline == 1 ? 8 : 3);
        TurnResult editorAction = world.getEditor().act(world);
        if (reaction == 1) { world.changePanic(5); world.changeReputation(5); }
        if (reaction == 2) { world.changePanic(22); world.changeChaos(8); world.changeTrust(-5); }
        if (reaction == 3) { world.changePanic(12); world.changeAdHype(7); }
        int rival = input.readChoice("Что делает конкурент Шприца? 1 — публикует разоблачение; 2 — спокойно переманивает пациентов; 3 — предлагает сотрудничество: ", 1, 3);
        TurnResult rivalResult;
        if (rival == 1) rivalResult = world.getRivalDoctor().startCampaign(world, true);
        else if (rival == 2) rivalResult = world.getRivalDoctor().startCampaign(world, false);
        else { world.changeCompetitorInfluence(-5); world.changeChaos(4); rivalResult = new TurnResult("Конкурент неожиданно предложил Шприцу объединить клиники.\n"); }
        scenes.add("Утром газета «Лунная правда» вышла с заголовком \n" + headlines[headline - 1] + ". Жители отреагировали так бурно, что телефон клиники едва не перегрелся. \n" + rivalResult.storyText() + " " + editorAction.storyText() + " Шприц понял: обычным рабочим днём это уже не будет.\n");
        System.out.println("Популярность доктора взлетела, но вместе с ней выросло напряжение в городе.\n");
    }

    private void scene2() {
        header("СЦЕНА 2. КЛИНИКА НА ГРАНИ НЕРВНОГО СРЫВА");
        DoctorSpritz doctor = world.getDoctor();
        int priceChoice = input.readChoice("Что делает Шприц с ценой приёма? 1 — утраивает; 2 — оставляет прежней; 3 — вводит VIP-приём: ", 1, 3);
        int fee = switch (priceChoice) { case 1 -> 45; case 2 -> 15; default -> 30; };
        try { doctor.setTreatmentFee(fee); }
        catch (InvalidFeeException e) { System.out.println(e.getMessage()); try { doctor.setTreatmentFee(15); } catch (InvalidFeeException ignored) { /* значение 15 заведомо допустимо */ } }
        if (priceChoice == 1) { world.changePanic(8); world.changeTrust(-12); world.changeAdHype(5); }
        else if (priceChoice == 2) { world.changeTrust(12); world.changeReputation(8); }
        else { world.changeAdHype(10); world.changeTrust(-4); doctor.changeCoins(10); }
        int service = input.readChoice("Как организовать приём? 1 — принимать всех по очереди; 2 — открыть запись; 3 — принимать только VIP: ", 1, 3);
        doctor.setPhoneActive(service != 3);
        TurnResult treatment = doctor.act(world, service);
        int phoneCalls = doctor.handlePhoneCalls(world, false);
        if (service == 1) { world.changeTrust(5); world.changeChaos(5); }
        else if (service == 2) { world.changeChaos(-5); world.changeTrust(7); }
        else { world.changeTrust(-10); world.changePanic(7); }
        scenes.add("У дверей клиники собрались жители со всей Холерной улицы. \nШприц " + (priceChoice == 1 ? "решил, что популярность — отличный повод поднять цену\n" : priceChoice == 2 ? "не стал наживаться на ажиотаже и сохранил прежнюю цену\n" : "открыл отдельный VIP-приём\n") + ". " + treatment.storyText() + " По телефону обработано звонков: " + phoneCalls + ". Система записи \n" + (service == 1 ? "не выдержала наплыва, и очередь начала жить собственной жизнью\n" : service == 2 ? "помогла немного успокоить толпу" : "вызвала недовольство тех, кому VIP-статус был не по карману") + ".");
        System.out.println(treatment.storyText());
        world.advanceTime();
    }

    private void scene3() {
        header("СЦЕНА 3. НЕЗНАЙКА ВЫХОДИТ В ЭФИР");
        int choice = input.readChoice("Что делает Незнайка? 1 — снимает обзор клиники; 2 — становится лицом рекламы; 3 — пытается помирить врачей: ", 1, 3);
        Neznaika neznaika = world.getNeznaika();
        String event;
        if (choice == 1) {
            neznaika.setOnPorch(true); TurnResult result = neznaika.act(world);
            world.changeAdHype(12); world.changeChaos(8);
            event = "Незнайка включил камеру и записал обзор клиники. " + result.storyText() + " \nРолик разошёлся по лунным чатам быстрее, чем слух о бесплатном мороженом.";
        } else if (choice == 2) {
            neznaika.setOnPorch(true);
            neznaika.applyAdvertisement(new AdCampaign("Лечись у Шприца!", AdChannel.PUZZLE_AD, 14, false));
            TurnResult posterResult = world.getPosterBoy().act(world);
            world.changeReputation(5); world.changeChaos(4);
            event = "Незнайка согласился стать лицом рекламной кампании. На плакате он улыбался так уверенно, \nбудто лично проверил все медицинские дипломы Луны. " + posterResult.storyText();
        } else {
            world.changeTrust(8); world.changeCompetitorInfluence(-4); world.changeChaos(-3);
            neznaika.setOnPorch(false);
            TurnResult rest = neznaika.act(world);
            event = "Незнайка отправился мирить врачей. Он перепутал кабинеты, зато неожиданно заставил обоих \nконкурентов хотя бы пять минут разговаривать спокойно. После этого " + rest.storyText();
        }
        scenes.add(event);
        System.out.println(event);
    }

    private void scene4() {
        header("СЦЕНА 4. НЕПРЕДСКАЗУЕМОЕ ПРОИСШЕСТВИЕ");
        int event = world.getRandom().nextInt(4);
        String text;
        switch (event) {
            case 0 -> { world.changePanic(15); world.changeChaos(12); world.changeTrust(-5); text = "В газете по ошибке напечатали объявление о бесплатном лечении. К клинике пришли даже те, кто вообще не собирался болеть.\n"; }
            case 1 -> { world.changeAdHype(12); world.changeChaos(10); world.changeCompetitorInfluence(5); text = "В сети завирусился странный ролик: конкурент Шприца пытается объяснить, почему его очередь короче. Комментарии оказались беспощадны.\n"; }
            case 2 -> { world.changeTrust(10); world.changePanic(-10); world.changeReputation(5); text = "Несколько пациентов публично поблагодарили Шприца. На фоне скандалов это выглядело почти как чудо и немного успокоило город.\n"; }
            default -> { world.changeChaos(18); world.changeAdHype(8); text = "Незнайка случайно опубликовал черновик рекламного слогана. Фраза «лечим не диагноз, а вайб» стала главным мемом недели.\n"; }
        }
        System.out.println("Случайное событие: " + text);
        for (CityAsset asset : world.getAssets()) asset.tickEconomy(world);
        LunarShorty resident = world.getResidents().get(world.getRandom().nextInt(world.getResidents().size()));
        TurnResult residentAction = resident.act(world);
        int factoryRevenue = 0;
        for (CityAsset asset : world.getAssets()) {
            if (asset instanceof FactoryAsset factory) factoryRevenue += factory.getRevenue();
        }
        int response = input.readChoice("Как реагирует Шприц? 1 — честно объясняет ситуацию; 2 — пытается извлечь выгоду; 3 — обвиняет конкурента: ", 1, 3);
        if (response == 1) { world.changeTrust(10); world.changePanic(-8); world.changeReputation(5); }
        else if (response == 2) { /* дополнительные изменения применяются ниже */ }
        else {
            world.changeCompetitorInfluence(10); world.changeChaos(8); world.changeTrust(-7);
            TurnResult rivalAction = world.getRivalDoctor().act(world);
            text += " " + rivalAction.storyText();
        }
        if (response == 2) { world.getDoctor().changeCoins(20); world.changeAdHype(10); world.changeTrust(-8); }
        scenes.add(text + " " + residentAction.storyText() + " Выручка городских фабрик за всё время: " + factoryRevenue + " монет. \nШприц решил " + (response == 1 ? "не прятаться от жителей и открыто объяснить произошедшее\n" : response == 2 ? "превратить даже этот кризис в рекламную возможность\n" : "обвинить конкурента, после чего спор двух врачей стал главным городским шоу\n") + ".");
        world.advanceTime();
    }

    private void scene5() {
        header("СЦЕНА 5. ПОСЛЕДНИЙ ВЫПУСК");
        int choice = input.readChoice("Последнее решение Шприца: 1 — признать ошибки и снизить цены; 2 — продолжить зарабатывать на хайпе; 3 — объединиться с конкурентом; 4 — устроить грандиозное шоу: ", 1, 4);
        String finale;
        switch (choice) {
            case 1 -> { try { world.getDoctor().setTreatmentFee(10); } catch (InvalidFeeException ignored) { /* значение 10 допустимо */ } world.changeTrust(18); world.changeReputation(12); world.changePanic(-15); finale = "Шприц признал, что популярность вскружила ему голову, и вернул доступные цены. \nЖители не забыли скандалы, но впервые за долгое время поверили ему.\n"; }
            case 2 -> { world.getDoctor().changeCoins(35); world.changeAdHype(18); world.changePanic(10); world.changeTrust(-12); finale = "Шприц заказал ещё одну рекламную кампанию. \nДеньги потекли рекой, хотя жители уже не были уверены, лечат ли их или прогревают.\n"; }
            case 3 -> { world.changeCompetitorInfluence(-20); world.changeTrust(8); world.changeChaos(-8); world.changeReputation(8); finale = "Два врача заключили перемирие и открыли общую клинику. Конкуренция сменилась сотрудничеством, хотя оба продолжали спорить, чьё имя должно быть крупнее на вывеске.\n"; }
            default -> { world.changeAdHype(20); world.changeChaos(25); world.changePanic(12); finale = "На Холерной улице устроили грандиозное шоу. Незнайка вышел на сцену, конкурент запустил фейерверк, \nа Шприц объявил себя главным врачом галактики.\n"; }
        }
        scenes.add(finale);
        world.advanceTime();
        System.out.println(finale);
    }

    private String endingText(String title) {
        return switch (title) {
            case "Миллионер с Холерной улицы" -> "Шприц заработал целое состояние и стал самой обсуждаемой персоной Луны. \nПравда, теперь жители приходят к нему не только лечиться, но и спросить, как попасть в рекомендации.\n";
            case "Отмена года" -> "Жители отвернулись от доктора, а газеты ещё долго разбирали его рекламные обещания. \nДаже Незнайка отказался сниматься в новых роликах без договора и предоплаты.\n";
            case "Народный доктор" -> "Шприц снова стал врачом, которому доверяют. Очередь осталась, но теперь в ней чаще благодарят, чем возмущаются.\n";
            case "Лунный интернет сошёл с ума" -> "Город окончательно потерял связь с реальностью: каждый житель снимал своё разоблачение, \nа Незнайка получил предложение вести медицинское шоу.\n";
            case "Заговор конкурентов" -> "Конкурент перехватил инициативу. Позже выяснилось, что за газетными разоблачениями \nстоял план по объединению всех клиник под одним логотипом.\n";
            case "Идеальный провал" -> "Ни реклама, ни деньги, ни громкие заявления уже не помогали. Шприц закрыл приём на день, \nа жители решили хотя бы сегодня лечиться спокойствием.\n";
            default -> "Ни одна сторона не победила окончательно. Город устал от скандалов, но история Шприца ещё не закончена — \nна Луне всегда найдётся новый повод для сенсации.\n";
        };
    }

    private void header(String title) { System.out.println("=" + title + "="); }
}
