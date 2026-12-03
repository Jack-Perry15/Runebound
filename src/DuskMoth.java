public class DuskMoth extends Enemy {

	public DuskMoth() {
		super(20, 5);
	}

	@Override
	public boolean flies() {
		return true;
	}

	@Override
	public String getName() {
		return "Dusk Moth";
	}

}
