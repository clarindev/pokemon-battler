# Pokémon Battler 3000

Detta program implementerar två saker.
1. En utökad Pokédex där en användare kan skapa, redigera och radera enskilda Pokémon och dess attacker.
2. En Battler, stridsmotor, där en användare kan strida mot datorn. Eller se datorn strida "mot sig själv".

Programmet "representerar" den andra, avslutande, examinerande inlämningsuppgiften som berör programmering i en kurs för grundläggande Java‑programmering. Det bygger vidare på den första inlämningen, vilken bestod i att bygga tidigare nämnda Pokédex. Två viktiga syften med uppgiften är att ge utökad kunskap om vad objektorienterad programmering innebär, samt fortsatt träning i att tillämpa Javas standardbibliotek.

För att köra Pokémon Battler 3000 kan man, exempelvis, använda ett av följande två sätt:
- starta det via Maven
- klona det och köra det i en utvecklingsmiljö

Via Maven:
```bash
mvn compile exec:java
```

Att köra det med hjälp av en jar‑fil kommer att erbjudas senare när version 1.0 är helt färdig.

Java 21 fungerar inte, för att vara säker på att slippa problem gällande detta, kör Java 25. Vilket även POM‑filen säger.

Javadoc finns [här](https://clarindev.github.io/pokemon-battler/). Dock saknas, för tillfället, dokumentation gällande Battler och hela action‑paketet.

När programmet väl har startats så befinner sig användaren fortfarande i terminalfönstret och all interaktion sker via menyval och inmatningar.

## Arv, interfaces och polymorfism

Jag valde ett interface till det som är högst upp i hierarkin över de handlingar ("actions") en Pokémon kan utföra. Till stor del p.g.a. dessa (handlingarna) kan skilja sig mycket åt i vad de utför.

```java
public sealed interface BattleAction permits Attack, Potion {
    //...
}

public record Attack(String name, Type type, int baseDamage, int accuracy) implements BattleAction {
    //...
}

public final class Potion implements BattleAction {
    //,,,
}
```

Vad gäller hierarkin över spelare valde jag en abstrakt superklass. Detta då jag ville ha en konstruktor längst upp, samt att det ska vara enkelt att lägga till "saker" där som är tillgängliga för alla subklasser.

```java
public sealed abstract class Player permits TrainerPlayer, CpuPlayer {
    //...
    private final Pokemon pokemon;

    public Player(Pokemon pokemon) {
        this.pokemon = pokemon;
    }
    //...
}

public non-sealed class TrainerPlayer extends Player {
    private final Trainer trainer;

    public TrainerPlayer(Trainer trainer, Pokemon pokemon) {
        super(pokemon);
        this.trainer = trainer;
    }
    //...
}

public non-sealed class CpuPlayer extends Player {
    private final String name;

    public CpuPlayer(String name, Pokemon pokemon) {
        super(pokemon);
        this.name = name;
    }
    //...
}
```

## Skadeberäkning

```java
int damage = (int) (baseDamage * effectiveness * (criticalHit ? 2 : 1));
```

## VG-krav

1. Typeffektivitet hanteras i enum‑klassen Type. Visar hela klassen här (exklusive paket och importer), då den förklarar sig själv.

```java
/**
 * Represents the different types available in the Pokémon domain.
 */
public enum Type {
    ELECTRIC, FIRE, GRASS, NORMAL, WATER;

    /** Preferred way to get a collection of the types, alphabetically sorted. */
    public static final List<Type> TYPES = Arrays.stream(values())
        .sorted(Comparator.comparing(Type::toString)).toList();

    private static final double[][] EFFECTIVENESS = {
        /*                 - Defender -               */
        /* - Attacker -  | ELE  FIR  GRA  NOR  WAT    */
        /*   ELECTRIC */ { 1.0, 1.0, 1.0, 1.0, 2.0 },
        /*       FIRE */ { 1.0, 1.0, 2.0, 1.0, 0.5 },
        /*      GRASS */ { 1.0, 0.5, 1.0, 1.0, 2.0 },
        /*     NORMAL */ { 1.0, 1.0, 1.0, 1.0, 1.0 },
        /*      WATER */ { 1.0, 2.0, 0.5, 1.0, 1.0 }
    };

    /**
     * Returns the type effectiveness of this type against the given defender type.
     * @param defenderType the type of the Pokémon that is defending itself against an attack
     * @return the type effectiveness
     */
    public double effectivenessAgainst(Type defenderType) {
        return EFFECTIVENESS[TYPES.indexOf(this)][TYPES.indexOf(defenderType)];
    }

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
    }
}
```

2. Jag använder JSON, tillsammans med Jackson, som persistensformat. Pokémon‑samlingar och statistik sparas i JSON‑formatet.

3. Kritiska träffar:

```java
private static final int CRITICAL_HIT_CHANCE = 15;
//...
boolean criticalHit = (RANDOM.nextInt(100) < CRITICAL_HIT_CHANCE);
//...
if (criticalHit) {
    printlnStyled("* Kritisk träff! *", YELLOW, true, false);
}
```

4. Persistent statistik är implementerad, och finns åtkomlig via menyn.

## Avslut

Varje användare har tillgång till sin egen mapp för sparande av data.

Innan jag ser det som att version 1.0 är färdig ska jag förbättra hur "CPU‑spelare" väljer handlingar. Samt skriva den sista Javadoc‑dokumentationen.

Det är naturligtvis inte bra (minst sagt) att uppgiften lämnas in så sent. Med detta sagt: Jag har haft väldigt roligt när jag jobbat med den. Jag har skrivit kod tidigare, men det var lite drygt ett decennium sedan nu. Det har varit perfekt att få göra en lite mer omfattande applikation. Testa nyheter (för mig) i språket, klura ut lösningar, sätta sig in i specifikationen och försöka bygga vad som efterfrågas.