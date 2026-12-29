
import engine.StoryEngine;
import entities.CityAsset;
import entities.DoctorSpritz;
import entities.FactoryAsset;
import entities.LunarShorty;
import entities.NewspaperEditor;
import entities.Neznaika;
import entities.RivalDoctor;
import entities.StreetPosterBoy;
import enums.MobilityState;
import ui.ConsoleInputHandler;
import world.WorldState;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.NoSuchElementException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Random random = new Random();

        DoctorSpritz doctor = new DoctorSpritz("Доктор Шприц", 100, 40, 15);
        Neznaika neznaika = new Neznaika("Незнайка", 100, 10, 25);
        NewspaperEditor editor = new NewspaperEditor("Редактор", 100, 30, "Лунная правда", 65);
        RivalDoctor rival = new RivalDoctor("Доктор Пилюлькин", 100, 55, 25);
        StreetPosterBoy posterBoy = new StreetPosterBoy("Расклейщик", 100, 5, true);

        List<LunarShorty> residents = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            boolean skeptic = i % 3 == 0;
            int health = 20 + random.nextInt(75);
            int coins = 15 + random.nextInt(35);
            MobilityState mobility = health < 50 ? MobilityState.BEDRIDDEN_CALLING : MobilityState.CAN_WALK;

            residents.add(new LunarShorty("Коротышка #" + i, health, coins, mobility, skeptic));
        }

        List<CityAsset> assets = new ArrayList<>();
        assets.add(new FactoryAsset("Фабрика мороженого", 2, "Мороженое", true));
        assets.add(new FactoryAsset("Кондитерская", 3, "Коврижки", false));

        WorldState world = new WorldState(doctor, neznaika, editor, posterBoy, rival, residents, assets, random);

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleInputHandler input = new ConsoleInputHandler(scanner);
            StoryEngine engine = new StoryEngine(world, input);

            try {
                engine.runStory();
            } catch (NoSuchElementException e) {
                System.out.println("Ввод завершён. Игра остановлена.");
            }
        }
    }
}
