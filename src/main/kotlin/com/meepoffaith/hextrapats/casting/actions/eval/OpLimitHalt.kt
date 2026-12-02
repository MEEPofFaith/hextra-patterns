package com.meepoffaith.hextrapats.casting.actions.eval

import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.getPositiveInt
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds

object OpLimitHalt : Action {
    override fun operate(
        env: CastingEnvironment,
        image: CastingImage,
        continuation: SpellContinuation
    ): OperationResult {
        val stack = image.stack.toMutableList()

        if (stack.isEmpty())
            throw MishapNotEnoughArgs(1, 0)
        val limit = stack.takeLast(1).getPositiveInt(0)
        stack.removeLast()

        //Copied from OpHalt
        var newStack = stack.toList()
        var newCont = continuation
        if((env.maxOpCount() - image.opsConsumed) < limit){
            var done = false
            while (!done && newCont is SpellContinuation.NotDone) {
                // Kotlin Y U NO destructuring assignment
                val newInfo = newCont.frame.breakDownwards(newStack)
                done = newInfo.first
                newStack = newInfo.second
                newCont = newCont.next
            }
            // if we hit no continuation boundaries (i.e. thoth/hermes exits), we've TOTALLY cleared the itinerary...
            if (!done) {
                // bomb the stack so we exit
                newStack = listOf()
            }
        }

        val image2 = image.withUsedOp().copy(stack = newStack)
        return OperationResult(image2, listOf(), newCont, HexEvalSounds.NORMAL_EXECUTE)
    }
}
