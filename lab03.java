class Equipment {
    private int level;
    private double speedPenalty; 

    public Equipment(int level, double speedPenalty) {
        this.level = level;
        this.speedPenalty = speedPenalty;
    }

    public void levelUp() {
        this.level++;
        this.speedPenalty += 0.5;
    }

    public int getLevel() {
        return level;
    }

    public double getSpeedPenalty() {
        return speedPenalty;
    }
}

class Sword extends Equipment {
    private double baseDamage;

    public Sword(int level, double baseDamage, double speedPenalty) {
        super(level, speedPenalty);
        this.baseDamage = baseDamage;
    }

    public void levelUp() {
        super.levelUp();
        this.baseDamage += 5.0;     
    }

    public double getDamage() {
        return this.baseDamage;
    }
}

class Shield extends Equipment {
    private double baseDefense;

    public Shield(int level, double baseDefense, double speedPenalty) {
        super(level, speedPenalty);
        this.baseDefense = baseDefense;
    }

    public void levelUp() {
        super.levelUp();
        this.baseDefense += 3.0;    
    }

    public double getDefense() {
        return this.baseDefense;
    }
}

class RPGCharacter {
    private String name;
    private int level;
    private double maxHp;
    private double currentHp;
    private double maxMana;
    private double baseRunSpeed;
    private boolean isDead;

    private Sword equippedSword;
    private Shield equippedShield;

    public RPGCharacter(String name, int level, double baseRunSpeed) {
        this.name = name;
        this.level = level;
        this.baseRunSpeed = baseRunSpeed;
        this.equippedSword = null;
        this.equippedShield = null;
        this.isDead = false;
        updateStats();
        this.currentHp = this.maxHp;
    }

    private void updateStats() {
        this.maxHp = 100 + (this.level - 1) * 20;
        this.maxMana = 50 + (this.level - 1) * 10;
    }

    public boolean isDead() {
        return this.isDead;
    }

    public void respawn() {
        if (!this.isDead) {
            System.out.println(this.name + " is already alive!");
            return;
        }
        this.isDead = false;
        this.currentHp = this.maxHp;
        System.out.println(">> " + this.name + " has respawned with full HP (" + this.currentHp + ")!");
    }

    public void levelUp() {
        if (this.isDead) {
            System.out.println(this.name + " is dead and cannot level up. Please respawn first.");
            return;
        }
        this.level++;
        updateStats();
        this.currentHp = this.maxHp;  
        System.out.println(">> " + this.name + " leveled up to Lv." + this.level + "!");
    }

    public void equipSword(Sword sword) {
        this.equippedSword = sword;
    }

    public void equipShield(Shield shield) {
        this.equippedShield = shield;
    }

    public double getRunSpeed() {
        double currentSpeed = this.baseRunSpeed;
        if (this.equippedSword != null) {
            currentSpeed -= this.equippedSword.getSpeedPenalty();
        }
        if (this.equippedShield != null) {
            currentSpeed -= this.equippedShield.getSpeedPenalty();
        }
        return Math.max(0, currentSpeed); 
    }

    public void attack(RPGCharacter target) {
        if (this.isDead) {
            System.out.println(this.name + " is dead and cannot attack! Please respawn first.");
            return;
        }
        if (target.isDead()) {
            System.out.println(target.name + " is already dead!");
            return;
        }

        double damage = (this.equippedSword != null) ? this.equippedSword.getDamage() : 5.0; 
        System.out.println(this.name + " attacks " + target.name + "!");
        target.receiveDamage(damage);

        if (target.isDead()) {
            System.out.println(this.name + " defeated " + target.name + "!");
            this.levelUp();
        }
    }

    public void receiveDamage(double incomingDamage) {
        if (this.isDead) return;

        double damageReduction = (this.equippedShield != null) ? this.equippedShield.getDefense() : 0.0;
        double netDamage = Math.max(0, incomingDamage - damageReduction);
        this.currentHp = Math.max(0, this.currentHp - netDamage);

        System.out.println(this.name + " took " + netDamage + " damage (HP: " + this.currentHp + "/" + this.maxHp + ")");

        if (this.currentHp == 0) {
            this.isDead = true;
            System.out.println("!! " + this.name + " has died !!");
        }
    }

    public void printStatus() {
        String statusText = isDead ? " [DEAD]" : " [ALIVE]";
        System.out.println("=== " + name + " (Lv." + level + ")" + statusText + " ===");
        System.out.println("HP: " + currentHp + "/" + maxHp + " | Mana: " + maxMana);
        System.out.println("Run Speed: " + getRunSpeed());
        System.out.println("Sword: " + (equippedSword != null ? "Lv." + equippedSword.getLevel() + " (DMG: " + equippedSword.getDamage() + ")" : "None"));
        System.out.println("Shield: " + (equippedShield != null ? "Lv." + equippedShield.getLevel() + " (DEF: " + equippedShield.getDefense() + ")" : "None"));
        System.out.println();
    }
}

public class lab03 {
    public static void main(String[] args) {
        RPGCharacter hero = new RPGCharacter("Arthur", 1, 10.0);
        RPGCharacter enemy = new RPGCharacter("Goblin", 1, 8.0);

        Sword excalibur = new Sword(1, 60.0, 1.5);
        Shield aegis = new Shield(1, 10.0, 2.0);

        hero.equipSword(excalibur);
        enemy.equipShield(aegis);

        hero.printStatus();
        enemy.printStatus();

        hero.attack(enemy);
        hero.attack(enemy);
        enemy.attack(hero);

        hero.printStatus();
        enemy.printStatus();

        enemy.respawn();
        enemy.attack(hero);
        
        hero.printStatus();
        enemy.printStatus();
    }
}