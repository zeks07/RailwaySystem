package railway.cargo

sealed class Cargo {
    abstract fun merge(other: Cargo): Cargo

    abstract fun unload(type: Int): Cargo

    abstract fun load(type: Int): Cargo

    companion object {
        val NO_TRAIN: Cargo = NoTrain
        val ANY_CARGO: Cargo = AnyCargo
    }

    data class CargoSet(val cargo: Set<Int> = emptySet()) : Cargo() {
        override fun merge(other: Cargo): Cargo =
            when (other) {
                is NoTrain -> this
                is AnyCargo -> AnyCargo
                is CargoSet -> CargoSet(cargo + other.cargo)
            }

        override fun unload(type: Int): Cargo = CargoSet(cargo - type)

        override fun load(type: Int): Cargo = CargoSet(cargo + type)

        override fun toString(): String = cargo.joinToString(", ", "{", "}")
    }

    object NoTrain : Cargo() {
        override fun merge(other: Cargo): Cargo = other

        override fun unload(type: Int): Cargo = this

        override fun load(type: Int): Cargo = this

        override fun toString(): String = "No Train"
    }

    object AnyCargo : Cargo() {
        override fun merge(other: Cargo): Cargo = this

        override fun unload(type: Int): Cargo = this

        override fun load(type: Int): Cargo = this

        override fun toString(): String = "Any Cargo"
    }
}