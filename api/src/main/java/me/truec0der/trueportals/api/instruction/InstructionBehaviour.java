package me.truec0der.trueportals.api.instruction;

/** Effects applied while preparing the chain, before any handlers run. */
public enum InstructionBehaviour {
    /** Cancels the triggering game event even if argument resolution later fails. */
    CANCEL_EVENT,
    /** Skips this handler and all remaining steps and groups for the current trigger. */
    STOP_CHAIN
}
