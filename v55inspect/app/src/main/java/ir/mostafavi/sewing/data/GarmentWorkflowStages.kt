package ir.mostafavi.sewing.data

/** The four customer-facing milestones used by Mostafavi atelier. */
object GarmentWorkflowStages {
    const val MEASUREMENT_AND_FABRIC = "اندازه‌گیری و تحویل پارچه"
    const val FIRST_FITTING = "پرو اول"
    const val SECOND_FITTING = "پرو دوم"
    const val DELIVERED = "تحویل لباس"

    val ordered: List<String> = listOf(
        MEASUREMENT_AND_FABRIC,
        FIRST_FITTING,
        SECOND_FITTING,
        DELIVERED
    )

    /** Accept the previous app's final-stage label so existing records remain reportable. */
    fun isDelivered(stage: String): Boolean = stage == DELIVERED || stage == "تحویل‌شده"

    fun indexOf(stage: String): Int = ordered.indexOf(stage)
}
