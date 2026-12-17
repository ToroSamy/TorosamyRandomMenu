package net.torosamy.torosamyRandomMenu.data

// 记录玩家触发的相关数据
class ExecuteData {
    private val executeSuccessTimes = HashMap<Int, Int>()

    fun success(slot: Int) {
        this.executeSuccessTimes[slot] = lookup(slot) + 1
    }

    fun lookup(slot: Int): Int {
        return this.executeSuccessTimes[slot] ?: 0
    }
}