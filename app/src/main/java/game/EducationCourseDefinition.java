package game;

/** Education / training course catalog entry (16 slots). */
public final class EducationCourseDefinition {

    public String name = "";
    public int externalId;
    public int minOfficeTier;
    public int iconIndex;
    public int costMan;
    public int successRollMax;
    public final EducationCourseStatEffect[] statEffects = new EducationCourseStatEffect[5];

    public EducationCourseDefinition() {
        for (int statCategoryIndex = 0; statCategoryIndex < statEffects.length; statCategoryIndex++) {
            statEffects[statCategoryIndex] = new EducationCourseStatEffect();
        }
    }
}
