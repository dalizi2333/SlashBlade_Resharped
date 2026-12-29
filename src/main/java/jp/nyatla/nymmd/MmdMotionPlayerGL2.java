package jp.nyatla.nymmd;

import jp.nyatla.nymmd.types.*;


/** Motion-only adapter. The PMD is a bone rig, never a second mesh to draw. */
public final class MmdMotionPlayerGL2 extends MmdMotionPlayer {
    @Override
    protected void onUpdateSkinningMatrix(MmdMatrix[] matrices) {
        // LayerMainBlade consumes hardpointA and hardpointB directly.
    }
}
