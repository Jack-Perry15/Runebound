public class MireWraith extends Enemy {

	public MireWraith() {
		super(60, 7);
	}

	public void specialAttack() {
	
	}

	@Override
	public boolean flies() {
		return true;
	}

	@Override
	public String getName() {
		return "Mire Wraith";
	}

}
