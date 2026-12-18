package pe.inicteluni.appalta2.data.models


data class RecentMonitoringLocal(
    val cropFieldId: Long,
    val parcelName: String,
    val dateKey: String,
    val capturedAt: Long,
    val treesCount: Int,
    val leavesCount: Int,
    val conditionsCount: Int
)

data class MonitoringTreeLocal(
    val treeId: Long,
    val treeCode: String,
    val referenceImagePath: String?,
    val leaves: List<MonitoringLeafLocal>,
    val conditionSummaries: List<MonitoringConditionSummary>
)

data class MonitoringLeafLocal(
    val diagnosisId: Long,
    val imagePath: String,
    val capturedAt: Long,
    val sideLeaf: String,
    val conditions: List<String>
)

data class MonitoringConditionSummary(
    val name: String,
    val sideLeaf: String,
    val leavesCount: Int
)
