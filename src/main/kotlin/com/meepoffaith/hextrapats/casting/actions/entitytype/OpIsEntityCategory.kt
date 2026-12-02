package com.meepoffaith.hextrapats.casting.actions.entitytype

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.entity.Entity
import java.util.function.Predicate

class OpIsEntityCategory(val checker : Predicate<Entity>) : ConstMediaAction {
    override val argc = 1
    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val ent = args.getEntity(0)
        return checker.test(ent).asActionResult
    }
}
