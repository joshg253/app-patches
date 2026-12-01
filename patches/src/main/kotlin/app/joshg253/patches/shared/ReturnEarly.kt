package app.joshg253.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/**
 * Makes the method return immediately with a default value
 * (void, false, 0, or null depending on the return type).
 */
internal fun MutableMethod.returnEarly() {
    when (returnType.first()) {
        'V' -> addInstruction(0, "return-void")
        'J', 'D' -> addInstructions(
            0,
            """
                const-wide/16 v0, 0x0
                return-wide v0
            """
        )
        'L', '[' -> addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
        else -> addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}
