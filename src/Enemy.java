public class Enemy {

	private int hp;
	private int maxHp;
	private int damage;

	private double x;
	private double y;
	private double velocityY = 0;
	private int deadTimer = 0;

	private int type = 0;
	private int step = 0;
	private int stepTimer = 0;
	private int attackTimer = 0;
	private int cooldown = 0;
	private boolean attackUp = false;
	private boolean moving = false;

	public Enemy(int hp, int damage) {
		this.hp = hp;
		this.maxHp = hp;
		this.damage = damage;
	}

	public boolean isAlive() {
		return hp > 0;
	}

	public void takeDamage(int amount) {
		hp = hp - amount;
		if (hp < 0) {
			hp = 0;
		}
	}

	public void addDeadTime() {
		deadTimer++;
	}

	public int getDeadTime() {
		return deadTimer;
	}

	public void revive() {
		hp = maxHp;
		deadTimer = 0;
		velocityY = 0;
		step = 0;
		stepTimer = 0;
		attackTimer = 0;
		moving = false;
	}

	public void setPosition(double x, double y) {
		this.x = x;
		this.y = y;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}

	public double getVelocityY() {
		return velocityY;
	}

	public void setVelocityY(double velocityY) {
		this.velocityY = velocityY;
	}

	public void updateStep() {
		stepTimer++;
		int stepTime = 60;
		if (moving) {
			stepTime = 25;
		}
		if (stepTimer >= stepTime) {
			stepTimer = 0;
			if (step == 0) {
				step = 1;
			} else {
				step = 0;
			}
		}
	}

	public int getStep() {
		return step;
	}

	public void setMoving(boolean moving) {
		this.moving = moving;
	}

	public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}

	public int getAttackTimer() {
		return attackTimer;
	}

	public void setAttackTimer(int attackTimer) {
		this.attackTimer = attackTimer;
	}

	public int getCooldown() {
		return cooldown;
	}

	public void setCooldown(int cooldown) {
		this.cooldown = cooldown;
	}

	public boolean isAttackUp() {
		return attackUp;
	}

	public void setAttackUp(boolean attackUp) {
		this.attackUp = attackUp;
	}

	//how far away (in pixels) the enemy can hit you from
	public int getReach() {
		return 40;
	}

	public boolean flies() {
		return false;
	}

	public void attack(Character target) {
		target.takeDamage(damage);
	}

	public String getName() {
		return "Enemy";
	}

	public int getHp() {
		return hp;
	}

	public int getMaxHp() {
		return maxHp;
	}

	public int getDamage() {
		return damage;
	}

}
