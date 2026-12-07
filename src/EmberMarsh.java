import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

public class EmberMarsh extends Level {

	public EmberMarsh() {
		super(setEs(), new EmberMarshBackground(), setPlats(), setRunes());
	}

	public static Queue<Enemy> setEs() {
		Queue<Enemy> enemies = new LinkedList<Enemy>();
		for (int i = 0; i < 5; i++) {
			enemies.add(new CinderGnat());
			enemies.add(new MagmaToad());
			enemies.add(new CharredStalker());
		}
		return enemies;
	}

	public static ArrayList<Rune> setRunes() {
		ArrayList<Rune> runes = new ArrayList<Rune>();
		Rune lightning = new Rune("Lightning Rune", "Lightning", 8);
		lightning.setPosition(6084, 1368);
		runes.add(lightning);
		return runes;
	}

	public static Platform[][] setPlats() {
		Platform[][] plats = new Platform[1][1];
		try {
			Scanner in = new Scanner(new File("emberLevel.txt"));

			String word = in.next();
			while (!word.equals("map")) {
				word = in.next();
			}
			int cols = in.nextInt();
			int rows = in.nextInt();
			in.nextLine();

			plats = new Platform[rows][cols];
			for (int row = 0; row < rows; row++) {
				String line = in.nextLine();
				for (int col = 0; col < cols; col++) {
					if (line.charAt(col) == '#') {
						plats[row][col] = new Platform(col * 16, row * 16, 16, 16, true);
					} else if (line.charAt(col) == '=') {
						plats[row][col] = new Platform(col * 16, row * 16, 16, 16, false);
					}
				}
			}
			in.close();
		} catch (IOException e) {
			System.out.println("Could not load emberLevel.txt: " + e);
		}
		return plats;
	}

}
