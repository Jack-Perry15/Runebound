public class DrownedAngler extends Enemy {

	public DrownedAngler() {
		super(44, 7);
	}

	@Override
	public boolean flies() {
		return true;
	}

	@Override
	public String getName() {
		return "Drowned Angler";
	}

}
