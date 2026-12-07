import java.util.ArrayList;
import java.util.Queue;

public class Level {

	private Queue<Enemy> enemies;
	private Background background;
	private Platform[][] platforms;
	private ArrayList<Rune> runes;

	public Level(Queue<Enemy> enemies, Background background, Platform[][] platforms, ArrayList<Rune> runes) {
		this.enemies = enemies;
		this.background = background;
		this.platforms = platforms;
		this.runes = runes;
	}

	public Queue<Enemy> getEnemies() {
		return enemies;
	}

	public Background getBackground() {
		return background;
	}

	public Platform[][] getPlatforms() {
		return platforms;
	}

	public ArrayList<Rune> getRunes() {
		return runes;
	}

}
