package com.meepoffaith.hextrapats.casting.arithmetic.operators.vec

import at.petrak.hexcasting.api.casting.arithmetic.IterPair
import at.petrak.hexcasting.api.casting.arithmetic.TripleIterable
import at.petrak.hexcasting.api.casting.arithmetic.operator.OperatorBasic
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.mishaps.MishapDivideByZero
import at.petrak.hexcasting.common.casting.arithmetic.operator.vec.OperatorVec3Delegating.triplicate
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes.DOUBLE
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes.VEC3
import com.meepoffaith.hextrapats.casting.arithmetic.NumArithmetic
import com.meepoffaith.hextrapats.util.MultiPreds
import net.minecraft.util.math.Vec3d
import java.util.function.BiFunction

// Replica of base hex OperatorVec3Delegating, but targets my NumArithmetic
class OperatorHextraVec3Delegating(val op : BiFunction<Vec3d, Vec3d, Iota>?, val fallback : HexPattern)
    : OperatorBasic(2, MultiPreds.any(VEC3, DOUBLE)
) {
    val fb : OperatorBasic = NumArithmetic.getOperator(fallback) as OperatorBasic

    override fun apply(iotas: Iterable<Iota>, env: CastingEnvironment): Iterable<Iota> {
        val it = iotas.iterator()
        val left = it.next()
        val right = it.next()
        try{
            if(op != null && left is Vec3Iota && right is Vec3Iota){
                return listOf(op.apply(left.vec3, right.vec3))
            }
            val lh = if (left is Vec3Iota) left.vec3 else triplicate(downcast(left, DOUBLE).double)
            val rh = if (right is Vec3Iota) right.vec3 else triplicate(downcast(right, DOUBLE).double)

            return TripleIterable(
                fb.apply(IterPair(DoubleIota(lh.x), DoubleIota(rh.x)), env),
                fb.apply(IterPair(DoubleIota(lh.y), DoubleIota(rh.y)), env),
                fb.apply(IterPair(DoubleIota(lh.z), DoubleIota(rh.z)), env)
            ) { x, y, z ->
                Vec3Iota(
                    Vec3d(
                        downcast(x, DOUBLE).double,
                        downcast(y, DOUBLE).double,
                        downcast(z, DOUBLE).double
                    )
                )
            }
        }catch(e: MishapDivideByZero){
            throw MishapDivideByZero.of(left, right, e.suffix)
        }
    }
}
