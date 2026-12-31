package com.alicezee.foodmod.player;

import com.alicezee.foodmod.nutrition.Allergen;
import com.alicezee.foodmod.nutrition.DailyValues;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class PlayerNutrition {
    public static final Codec<Fitness.DayRecord> DAY_CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.fieldOf("eaten").forGetter(Fitness.DayRecord::eaten),
            Codec.FLOAT.fieldOf("burned").forGetter(Fitness.DayRecord::burned),
            Codec.FLOAT.fieldOf("protein").forGetter(Fitness.DayRecord::protein),
            Codec.FLOAT.fieldOf("fat").forGetter(Fitness.DayRecord::fat),
            Codec.FLOAT.fieldOf("sugar").forGetter(Fitness.DayRecord::sugar),
            Codec.FLOAT.fieldOf("fiber").forGetter(Fitness.DayRecord::fiber)
    ).apply(i, Fitness.DayRecord::new));

    public static final Codec<PlayerNutrition> CODEC = net.minecraft.nbt.CompoundTag.CODEC.xmap(PlayerNutrition::load, PlayerNutrition::saveTag);

    public float hydrationMl = DailyValues.HYDRATION_ML;
    public float calories = DailyValues.CALORIES;
    public float carbs = DailyValues.CARBS;
    public float proteinToday;
    public float fatToday;
    public float sugarToday;
    public float fiberToday;
    public float caloriesEatenToday;
    public float caloriesBurnedToday;
    public float caffeineMg;
    public int spiceTolerance = 1;
    public int spicyMealsCount;
    public int daysSinceSpicyMeal;
    public boolean allergiesRolled;
    public final EnumSet<Allergen> allergies = EnumSet.noneOf(Allergen.class);
    public final List<Fitness.DayRecord> history = new ArrayList<>();
    public float prevProtein = DailyValues.PROTEIN;
    public float prevFat = DailyValues.FAT;
    public float prevSugar = DailyValues.SUGAR;
    public float prevFiber = DailyValues.FIBER;
    public long lastSeenDay = -1;
    public long lastRolloverDay = -1;
    public int caffeineHurtTimer;
    public Fitness.BodyTier bodyTier = Fitness.BodyTier.VERY_FIT;
    public boolean dirty;
    public float lastSyncedCaffeine;
    public Fitness.BodyTier lastSyncedBody = Fitness.BodyTier.VERY_FIT;

    public PlayerNutrition() {}

    public net.minecraft.nbt.CompoundTag saveTag() {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putFloat("hydrationMl", hydrationMl);
        tag.putFloat("calories", calories);
        tag.putFloat("carbs", carbs);
        tag.putFloat("proteinToday", proteinToday);
        tag.putFloat("fatToday", fatToday);
        tag.putFloat("sugarToday", sugarToday);
        tag.putFloat("fiberToday", fiberToday);
        tag.putFloat("caloriesEatenToday", caloriesEatenToday);
        tag.putFloat("caloriesBurnedToday", caloriesBurnedToday);
        tag.putFloat("caffeineMg", caffeineMg);
        tag.putInt("spiceTolerance", spiceTolerance);
        tag.putInt("spicyMealsCount", spicyMealsCount);
        tag.putInt("daysSinceSpicyMeal", daysSinceSpicyMeal);
        tag.putBoolean("allergiesRolled", allergiesRolled);
        net.minecraft.nbt.ListTag allergyTag = new net.minecraft.nbt.ListTag();
        for (String id : allergyIds()) {
            allergyTag.add(net.minecraft.nbt.StringTag.valueOf(id));
        }
        tag.put("allergies", allergyTag);
        net.minecraft.nbt.ListTag historyTag = new net.minecraft.nbt.ListTag();
        for (Fitness.DayRecord day : history) {
            net.minecraft.nbt.CompoundTag dayTag = new net.minecraft.nbt.CompoundTag();
            dayTag.putFloat("eaten", day.eaten());
            dayTag.putFloat("burned", day.burned());
            dayTag.putFloat("protein", day.protein());
            dayTag.putFloat("fat", day.fat());
            dayTag.putFloat("sugar", day.sugar());
            dayTag.putFloat("fiber", day.fiber());
            historyTag.add(dayTag);
        }
        tag.put("history", historyTag);
        tag.putFloat("prevProtein", prevProtein);
        tag.putFloat("prevFat", prevFat);
        tag.putFloat("prevSugar", prevSugar);
        tag.putFloat("prevFiber", prevFiber);
        tag.putLong("lastSeenDay", lastSeenDay);
        tag.putLong("lastRolloverDay", lastRolloverDay);
        tag.putInt("caffeineHurtTimer", caffeineHurtTimer);
        tag.putString("bodyTier", bodyTier.id);
        return tag;
    }

    public static PlayerNutrition load(net.minecraft.nbt.CompoundTag tag) {
        PlayerNutrition data = new PlayerNutrition();
        data.hydrationMl = tag.contains("hydrationMl") ? tag.getFloat("hydrationMl") : DailyValues.HYDRATION_ML;
        data.calories = tag.contains("calories") ? tag.getFloat("calories") : DailyValues.CALORIES;
        data.carbs = tag.contains("carbs") ? tag.getFloat("carbs") : DailyValues.CARBS;
        data.proteinToday = tag.getFloat("proteinToday");
        data.fatToday = tag.getFloat("fatToday");
        data.sugarToday = tag.getFloat("sugarToday");
        data.fiberToday = tag.getFloat("fiberToday");
        data.caloriesEatenToday = tag.getFloat("caloriesEatenToday");
        data.caloriesBurnedToday = tag.getFloat("caloriesBurnedToday");
        data.caffeineMg = tag.getFloat("caffeineMg");
        data.spiceTolerance = tag.contains("spiceTolerance") ? tag.getInt("spiceTolerance") : 1;
        data.spicyMealsCount = tag.getInt("spicyMealsCount");
        data.daysSinceSpicyMeal = tag.getInt("daysSinceSpicyMeal");
        data.allergiesRolled = tag.getBoolean("allergiesRolled");
        net.minecraft.nbt.ListTag allergiesTag = tag.getList("allergies", net.minecraft.nbt.Tag.TAG_STRING);
        for (int i = 0; i < allergiesTag.size(); i++) {
            String id = allergiesTag.getString(i);
            for (Allergen allergen : Allergen.VALUES) {
                if (allergen.getSerializedName().equals(id)) {
                    data.allergies.add(allergen);
                }
            }
        }
        net.minecraft.nbt.ListTag historyTag = tag.getList("history", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < historyTag.size(); i++) {
            net.minecraft.nbt.CompoundTag dayTag = historyTag.getCompound(i);
            data.history.add(new Fitness.DayRecord(dayTag.getFloat("eaten"), dayTag.getFloat("burned"), dayTag.getFloat("protein"), dayTag.getFloat("fat"), dayTag.getFloat("sugar"), dayTag.getFloat("fiber")));
        }
        data.prevProtein = tag.contains("prevProtein") ? tag.getFloat("prevProtein") : DailyValues.PROTEIN;
        data.prevFat = tag.contains("prevFat") ? tag.getFloat("prevFat") : DailyValues.FAT;
        data.prevSugar = tag.contains("prevSugar") ? tag.getFloat("prevSugar") : DailyValues.SUGAR;
        data.prevFiber = tag.contains("prevFiber") ? tag.getFloat("prevFiber") : DailyValues.FIBER;
        data.lastSeenDay = tag.contains("lastSeenDay") ? tag.getLong("lastSeenDay") : -1L;
        data.lastRolloverDay = tag.contains("lastRolloverDay") ? tag.getLong("lastRolloverDay") : -1L;
        data.caffeineHurtTimer = tag.getInt("caffeineHurtTimer");
        data.bodyTier = tierById(tag.getString("bodyTier"));
        return data;
    }

    private static PlayerNutrition fromCodec(
            float hydrationMl, float calories, float carbs,
            float proteinToday, float fatToday, float sugarToday, float fiberToday,
            float caloriesEatenToday, float caloriesBurnedToday, float caffeineMg,
            int spiceTolerance, int spicyMealsCount, int daysSinceSpicyMeal,
            boolean allergiesRolled, List<String> allergies, List<Fitness.DayRecord> history,
            float prevProtein, float prevFat, float prevSugar, float prevFiber,
            long lastSeenDay, int caffeineHurtTimer, String bodyTier
    ) {
        PlayerNutrition data = new PlayerNutrition();
        data.hydrationMl = hydrationMl;
        data.calories = calories;
        data.carbs = carbs;
        data.proteinToday = proteinToday;
        data.fatToday = fatToday;
        data.sugarToday = sugarToday;
        data.fiberToday = fiberToday;
        data.caloriesEatenToday = caloriesEatenToday;
        data.caloriesBurnedToday = caloriesBurnedToday;
        data.caffeineMg = caffeineMg;
        data.spiceTolerance = spiceTolerance;
        data.spicyMealsCount = spicyMealsCount;
        data.daysSinceSpicyMeal = daysSinceSpicyMeal;
        data.allergiesRolled = allergiesRolled;
        for (String id : allergies) {
            for (Allergen allergen : Allergen.VALUES) {
                if (allergen.getSerializedName().equals(id)) {
                    data.allergies.add(allergen);
                }
            }
        }
        data.history.addAll(history);
        data.prevProtein = prevProtein;
        data.prevFat = prevFat;
        data.prevSugar = prevSugar;
        data.prevFiber = prevFiber;
        data.lastSeenDay = lastSeenDay;
        data.caffeineHurtTimer = caffeineHurtTimer;
        data.bodyTier = tierById(bodyTier);
        return data;
    }

    public List<String> allergyIds() {
        return allergies.stream().map(Allergen::getSerializedName).toList();
    }

    public void markDirty() {
        dirty = true;
    }

    public void addIntake(float kcal, float carbs, float protein, float fat, float sugar, float fiber, float hydration, float caffeine) {
        calories = clamp(calories + kcal, 0, DailyValues.CALORIES_CAP);
        this.carbs = clamp(this.carbs + carbs, 0, DailyValues.CARBS);
        proteinToday = clamp(proteinToday + protein, 0, DailyValues.PROTEIN);
        fatToday = clamp(fatToday + fat, 0, DailyValues.FAT);
        sugarToday = clamp(sugarToday + sugar, 0, DailyValues.SUGAR);
        fiberToday = clamp(fiberToday + fiber, 0, DailyValues.FIBER);
        hydrationMl = clamp(hydrationMl + hydration, 0, DailyValues.HYDRATION_ML);
        caffeineMg = Math.max(0, caffeineMg + caffeine);
        caloriesEatenToday += Math.max(0, kcal);
        markDirty();
    }

    public void drainFromExhaustion(float exhaustion, float kcalPerPoint) {
        calories = clamp(calories - exhaustion * kcalPerPoint, 0, DailyValues.CALORIES_CAP);
        carbs = clamp(carbs - exhaustion * DailyValues.EXHAUSTION_TO_CARBS, 0, DailyValues.CARBS);
        hydrationMl = clamp(hydrationMl - exhaustion * DailyValues.EXHAUSTION_TO_WATER_ML, 0, DailyValues.HYDRATION_ML);
        caloriesBurnedToday += exhaustion * kcalPerPoint;
        markDirty();
    }

    public void decayCaffeine() {
        float previous = caffeineMg;
        caffeineMg = Fitness.caffeineAfterTicks(caffeineMg, 1);
        if (caffeineMg < 0.01f) {
            caffeineMg = 0;
        }
        if (Math.abs(previous - caffeineMg) >= 0.25f || (previous > 0 && caffeineMg == 0)) {
            markDirty();
        }
    }

    public void rolloverDay() {
        prevProtein = proteinToday;
        prevFat = fatToday;
        prevSugar = sugarToday;
        prevFiber = fiberToday;
        history.add(new Fitness.DayRecord(caloriesEatenToday, caloriesBurnedToday, proteinToday, fatToday, sugarToday, fiberToday));
        while (history.size() > 7) {
            history.removeFirst();
        }
        proteinToday = fatToday = sugarToday = fiberToday = 0;
        caloriesEatenToday = caloriesBurnedToday = 0;
        daysSinceSpicyMeal++;
        if (daysSinceSpicyMeal > 0 && daysSinceSpicyMeal % 5 == 0) {
            spiceTolerance = Math.max(1, spiceTolerance - 1);
            spicyMealsCount = Math.max(0, (spiceTolerance - 1) * 5);
        }
        bodyTier = Fitness.tier(history);
        lastRolloverDay = lastSeenDay;
        markDirty();
    }

    public int rollStartingAllergies(RandomSource random) {
        if (allergiesRolled) {
            return allergies.size();
        }
        allergiesRolled = true;
        float roll = random.nextFloat();
        int count = roll < 0.25f ? 0 : roll < 0.75f ? 1 : 2;
        List<Allergen> pool = new ArrayList<>(List.of(Allergen.VALUES));
        for (int i = 0; i < count; i++) {
            allergies.add(pool.remove(random.nextInt(pool.size())));
        }
        markDirty();
        return count;
    }

    public Allergen gainRandomAllergy(RandomSource random) {
        List<Allergen> missing = new ArrayList<>();
        for (Allergen allergen : Allergen.VALUES) {
            if (!allergies.contains(allergen)) {
                missing.add(allergen);
            }
        }
        if (missing.isEmpty()) {
            return null;
        }
        Allergen gained = missing.get(random.nextInt(missing.size()));
        allergies.add(gained);
        markDirty();
        return gained;
    }

    public Allergen cureRandomAllergy(RandomSource random) {
        if (allergies.isEmpty()) {
            return null;
        }
        List<Allergen> current = new ArrayList<>(allergies);
        Allergen cured = current.get(random.nextInt(current.size()));
        allergies.remove(cured);
        markDirty();
        return cured;
    }

    public boolean hasAllergy(Allergen allergen) {
        return allergies.contains(allergen);
    }

    public boolean reactsTo(Set<Allergen> foodAllergens) {
        for (Allergen allergen : foodAllergens) {
            if (allergies.contains(allergen)) {
                return true;
            }
        }
        return false;
    }

    public void recordSpicyMeal() {
        spicyMealsCount++;
        daysSinceSpicyMeal = 0;
        spiceTolerance = Math.min(5, 1 + spicyMealsCount / 5);
        markDirty();
    }

    public boolean catchesFire(int heat) {
        return heat >= spiceTolerance + 2;
    }

    public void resetAll() {
        PlayerNutrition fresh = new PlayerNutrition();
        hydrationMl = fresh.hydrationMl;
        calories = fresh.calories;
        carbs = fresh.carbs;
        proteinToday = fatToday = sugarToday = fiberToday = 0;
        caloriesEatenToday = caloriesBurnedToday = 0;
        caffeineMg = 0;
        spiceTolerance = 1;
        spicyMealsCount = 0;
        daysSinceSpicyMeal = 0;
        allergies.clear();
        allergiesRolled = false;
        history.clear();
        prevProtein = DailyValues.PROTEIN;
        prevFat = DailyValues.FAT;
        prevSugar = DailyValues.SUGAR;
        prevFiber = DailyValues.FIBER;
        bodyTier = Fitness.BodyTier.VERY_FIT;
        caffeineHurtTimer = 0;
        markDirty();
    }

    public static PlayerNutrition copyOf(PlayerNutrition other) {
        return fromCodec(
                other.hydrationMl, other.calories, other.carbs,
                other.proteinToday, other.fatToday, other.sugarToday, other.fiberToday,
                other.caloriesEatenToday, other.caloriesBurnedToday, other.caffeineMg,
                other.spiceTolerance, other.spicyMealsCount, other.daysSinceSpicyMeal,
                other.allergiesRolled, other.allergyIds(), List.copyOf(other.history),
                other.prevProtein, other.prevFat, other.prevSugar, other.prevFiber,
                other.lastSeenDay, other.caffeineHurtTimer, other.bodyTier.id
        );
    }

    private static Fitness.BodyTier tierById(String id) {
        for (Fitness.BodyTier tier : Fitness.BodyTier.values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        return Fitness.BodyTier.VERY_FIT;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
