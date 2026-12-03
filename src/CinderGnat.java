public class CinderGnat extends Enemy {

	public CinderGnat() {
		super(16, 4);
	}

	@Override
	public boolean flies() {
		return true;
	}

	@Override
	public String getName() {
		return "Cinder Gnat";
	}

}
