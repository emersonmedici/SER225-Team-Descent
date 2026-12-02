package Level;

import Engine.Config;
//import Engine.GamePanel;
//import Engine.GameWindow;
import Engine.GraphicsHandler;
import Engine.Key;
import Engine.KeyLocker;
import Engine.Keyboard;
//import Engine.ScreenManager;
import EnhancedMapTiles.*;
import GameObject.GameObject;
import GameObject.Rectangle;
import GameObject.SpriteSheet;
import Lighting.Light;
import Lighting.PointLight;
import Lighting.SpotLight;
import Screens.*;
import Sound.SoundEffect;
import Sound.SoundManager;
import Utils.Direction;
import Utils.Point;
import java.util.ArrayList;

//import javax.swing.JFrame;
//import javax.swing.JPanel;

public abstract class Player extends GameObject {
    // values that affect player movement
    // these should be set in a subclass
    protected float walkSpeed = 0;
    protected int interactionRange = 1;
    protected Direction currentWalkingXDirection;
    protected Direction currentWalkingYDirection;
    protected Direction lastWalkingXDirection;
    protected Direction lastWalkingYDirection;

    // values used to handle player movement
    protected float moveAmountX, moveAmountY;
    protected float lastAmountMovedX, lastAmountMovedY;

    // values used to keep track of player's current state
    protected PlayerState playerState;
    protected PlayerState previousPlayerState;
    protected Direction facingDirection;
    protected Direction lastMovementDirection;

    // define keys
    protected KeyLocker keyLocker = new KeyLocker();
    protected Key MOVE_LEFT_KEY = Key.LEFT;
    protected Key MOVE_RIGHT_KEY = Key.RIGHT;
    protected Key MOVE_UP_KEY = Key.UP;
    protected Key MOVE_DOWN_KEY = Key.DOWN;
    protected Key INTERACT_KEY = Key.SPACE;

    // flashlight: a cone that follows the player and points where they last walked
    // the glow is a small circle of spill light so the player's own sprite isn't pitch black
    protected SpotLight flashlight = new SpotLight(0, 0, 288, 45);   // 6 tiles long, 90 degrees wide
    protected PointLight flashlightGlow = new PointLight(0, 0, 60);
    // how far in front of the player's center the beam starts (world px)
    protected float flashlightOffset = 12;

    protected boolean isLocked = false;
    // stamina is how full the bar is: 1 = full, 0 = empty
    // update() runs Config.TARGET_FPS (60) times a second, so per-frame amounts are a second's worth divided by that
    protected static final float MAX_STAMINA = 1f;
    // a full bar lasts 3 seconds of sprinting...
    protected static final float SPRINT_DRAIN_SECONDS = 3f;
    // ...and takes 8 seconds to refill from empty
    protected static final float FULL_REFILL_SECONDS = 8f;
    // how curved the refill is (see regenerateStamina):
    //   above 0 -- starts slow and speeds up as the bar fills (exponential growth); bigger = slower start, faster finish
    //   below 0 -- starts fast and slows down near the top
    //   0       -- a straight line, same speed the whole way
    protected static final float REGEN_CURVE = 2f;
    // after running out, Shift won't work again until the bar refills to 30%
    protected static final float STAMINA_RECOVER_AMOUNT = 0.3f;
    protected float stamina = MAX_STAMINA;
    protected boolean isSprinting = false;
    protected boolean isExhausted = false;

    // one footstep every 44 pixels walked: about 3 steps a second walking, 7 running, 1.5 in mud
    protected StepCounter footsteps = new StepCounter(44);
    // whether the player was standing on a vent tile last frame, so the vent sound only plays on the way in
    private boolean wasInVent = false;

    // values for player pick up, drop, and inventory

    protected CarriableObject carriedObject = null; //item currently being carried by the player, if any
    private final CarriableObject[] inventory = new CarriableObject[9]; // 9 inventory slots, numbered 1-9, with 0 being empty hands
    private int selectedInventorySlot = -1;
    private CarriableObject pendingPickupInspection;
    private static final Key[] INVENTORY_KEYS = {
        Key.ONE, Key.TWO, Key.THREE, Key.FOUR, Key.FIVE,
        Key.SIX, Key.SEVEN, Key.EIGHT, Key.NINE
    }; // number keys 1-9 on keyboard to select inventory slots. the 0 key for holding nothing.

    public int getSelectedInventorySlot() { return selectedInventorySlot; }
    public CarriableObject getCarriedObject() { return carriedObject; }

    public CarriableObject consumePickupInspection() {
        CarriableObject item = pendingPickupInspection;
        pendingPickupInspection = null;
        return item;
    }

    public boolean useEquippedItem() {
        return map != null && map.tryUseEquippedItem(this);
    }
    public boolean isLocked() { return isLocked; }

    public void suppressInspectionInputsUntilRelease() {
        // Inputs pressed in the inspection window must not trigger world actions on close.
        keyLocker.lockKey(INTERACT_KEY);
        for (Key key : INVENTORY_KEYS) keyLocker.lockKey(key);
        keyLocker.lockKey(Key.ZERO);
    }
    public int getInventorySize() { return inventory.length; }
    public CarriableObject getInventoryItem(int slot) { return inventory[slot]; }

    // moves players and its items from the previous map to the next map, and sets the player's position to the next map's player start position
    public void moveToMap(Map nextMap) {
        moveToMap(nextMap, nextMap.getPlayerStartPosition().x, nextMap.getPlayerStartPosition().y);
    }

    public void moveToMap(Map nextMap, float spawnX, float spawnY) {
        Map previousMap = map;
        setMap(nextMap);
        // move player to the next map
        setLocation(spawnX, spawnY);
        nextMap.setPlayer(this);

        unlock();
        stand(Direction.LEFT);
        moveAmountX = 0;
        moveAmountY = 0;
        lastAmountMovedX = 0;
        lastAmountMovedY = 0;
        wasInVent = false;
        currentWalkingXDirection = Direction.NONE;
        currentWalkingYDirection = Direction.NONE;
        lastWalkingXDirection = Direction.NONE;
        lastWalkingYDirection = Direction.NONE;
        lastMovementDirection = Direction.NONE;
        keyLocker.lockKey(INTERACT_KEY);

        // loops through the player inventory to check for items to move over
        for (CarriableObject item : inventory) {
            if (item == null) {
                continue;
            }
            if (previousMap != null) {
                previousMap.getEnhancedMapTiles().remove(item);
            }
            nextMap.addEnhancedMapTile(item);
            item.update(this);
            item.setEquipped(item == carriedObject);
        }
        updateFlashlight();
    }

    //selecting an empty slot (or -1 for empty hands) stores the current item.
    public void selectInventorySlot(int slot) {
        if (isLocked || slot < -1 || slot >= inventory.length) return;
        if (carriedObject != null) carriedObject.setEquipped(false);
        selectedInventorySlot = slot;
        carriedObject = slot == -1 ? null : inventory[slot];
        if (carriedObject != null) carriedObject.setEquipped(true);
    }

    //looks through all the inventory keys and selects what was pressed
    private void handleInventoryKeys() {
        for (int i = 0; i < INVENTORY_KEYS.length; i++) {
            Key key = INVENTORY_KEYS[i];
            if (Keyboard.isKeyUp(key)) keyLocker.unlockKey(key);
            else if (!keyLocker.isKeyLocked(key)) {
                keyLocker.lockKey(key);
                selectInventorySlot(i);
            }
        }
        //when key is let go, unlocks it
        if (Keyboard.isKeyUp(Key.ZERO)) keyLocker.unlockKey(Key.ZERO);
        else if (!keyLocker.isKeyLocked(Key.ZERO)) {
            keyLocker.lockKey(Key.ZERO);
            selectInventorySlot(-1);
        }
    }

    // Player health
    protected int health;
    protected int maxHealth;

    public Player(SpriteSheet spriteSheet, float x, float y, String startingAnimationName, int health) {
        super(spriteSheet, x, y, startingAnimationName);
        facingDirection = Direction.RIGHT;
        playerState = PlayerState.STANDING;
        previousPlayerState = playerState;
        this.affectedByTriggers = true;
        this.health = health;
        this.maxHealth = health;

        flashlight.setSteps(24);
        flashlightGlow.setIntensity(0.6f);
        flashlightGlow.setSteps(24);;  
        // walls stop both the beam and the little glow around the player
        flashlight.setCastsShadows(true);
        flashlightGlow.setCastsShadows(true);
    }

    public void update() {
        ArrayList<EnhancedMapTile> allEnhancedMapTiles = new ArrayList<>(map.enhancedMapTiles);
        ArrayList<EnhancedMapTile> sortedBlockedTiles = new ArrayList<>();
        ArrayList<EnhancedMapTile> sortedBlockedTiles2 = new ArrayList<>();

        for (int i = 0; i<allEnhancedMapTiles.size(); i++) {
            if (allEnhancedMapTiles.get(i) instanceof BlockedWallTile) {
                sortedBlockedTiles.add(allEnhancedMapTiles.get(i));
            }

            if (allEnhancedMapTiles.get(i) instanceof BlockedWallTile2) {
                sortedBlockedTiles2.add(allEnhancedMapTiles.get(i));
            }
        }

        // the walls are only in these lists until the frame they're removed, so each door's sound plays exactly once
        if (MiniGame.getIsCorrect() == true && !sortedBlockedTiles.isEmpty()) {
            SoundManager.play(SoundEffect.DOOR_OPEN);
        }
        if (MiniGame2.getWinGame() == true && !sortedBlockedTiles2.isEmpty()) {
            SoundManager.play(SoundEffect.DOOR_OPEN);
        }

        for (int j = 0; j<sortedBlockedTiles.size(); j++) {
            if (MiniGame.getIsCorrect() == true) {
                map.enhancedMapTiles.remove(sortedBlockedTiles.get(j));
            }
        }

        for (int j = 0; j<sortedBlockedTiles2.size(); j++) {
            if (MiniGame2.getWinGame() == true) {
                map.enhancedMapTiles.remove(sortedBlockedTiles2.get(j));
            }
        }

        handleInventoryKeys();
        // playerWalking turns this back on if the player is sprinting this frame
        isSprinting = false;
        if (!isLocked) {
            moveAmountX = 0;
            moveAmountY = 0;

            // if player is currently playing through level (has not won or lost)
            // update player's state and current actions, which includes things like determining how much it should move each frame and if its walking or jumping
            do {
                previousPlayerState = playerState;
                handlePlayerState();
            } while (previousPlayerState != playerState);

            // move player with respect to map collisions based on how much player needs to move this frame
            lastAmountMovedY = super.moveYHandleCollision(moveAmountY);
            lastAmountMovedX = super.moveXHandleCollision(moveAmountX);

            updateFootsteps();
            updateVentSound();

        }

        // outside the !isLocked check so stamina still refills during textboxes and cutscenes
        updateStamina();

        // the player is the "ears" for sounds that come from somewhere in the world, like the monster's footsteps
        SoundManager.setListener(getX() + getWidth() / 2f, getY() + getHeight() / 2f, map.getTileset().getScaledSpriteWidth());

        handlePlayerAnimation();

        // after movement, so the light is where the player ended up this frame
        updateFlashlight();

        updateLockedKeys();

        // update player's animation
        super.update();
        // Selected items also follow when they were outside the camera's update range.
        if (carriedObject != null) carriedObject.update(this);
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
        if (carriedObject != null) carriedObject.draw(graphicsHandler);
    }

    // based on player's current state, call appropriate player state handling method
    protected void handlePlayerState() {
        switch (playerState) {
            case STANDING:
                playerStanding();
                break;
            case WALKING:
                playerWalking();
                break;
        }
    }

    // player STANDING state logic
    protected void playerStanding() {
        if (!keyLocker.isKeyLocked(INTERACT_KEY) && Keyboard.isKeyDown(INTERACT_KEY)) {
            keyLocker.lockKey(INTERACT_KEY);
            interactOrDrop();
        }

        // if a walk key is pressed, player enters WALKING state
        if (Keyboard.isKeyDown(MOVE_LEFT_KEY) || Keyboard.isKeyDown(MOVE_RIGHT_KEY) || Keyboard.isKeyDown(MOVE_UP_KEY) || Keyboard.isKeyDown(MOVE_DOWN_KEY)) {
            playerState = PlayerState.WALKING;
        }
    }

    // player WALKING state logic
    protected void playerWalking() {
        if (!keyLocker.isKeyLocked(INTERACT_KEY) && Keyboard.isKeyDown(INTERACT_KEY)) {
            keyLocker.lockKey(INTERACT_KEY);
            interactOrDrop();
        }

        ArrayList<EnhancedMapTile> allEnhancedMapTiles = new ArrayList<>(map.enhancedMapTiles);
        ArrayList<EnhancedMapTile> sortedMudTiles = new ArrayList<>();
        boolean touching = false;

        for (int i = 0; i<allEnhancedMapTiles.size(); i++) {
            if (allEnhancedMapTiles.get(i) instanceof MudObject) {
                sortedMudTiles.add(allEnhancedMapTiles.get(i));
            }
        }

        for (int j = 0; j<sortedMudTiles.size(); j++) {
            if (touching(sortedMudTiles.get(j)) == true){
                touching = true;
            }
        }
        
        // Shift only counts if the player isn't out of breath
        boolean sprintHeld = Keyboard.isKeyDown(Key.SHIFT) && !isExhausted;

        if (sprintHeld == true && touching == false) {
            walkSpeed = 5f;
            isSprinting = true;
        } else if (sprintHeld == false && touching == true) {
            walkSpeed = 1.0f;
        } else {
            walkSpeed = 2.3f;
        }

        // if walk left key is pressed, move player to the left
        if (Keyboard.isKeyDown(MOVE_LEFT_KEY)) {
            moveAmountX -= walkSpeed;
            facingDirection = Direction.LEFT;
            currentWalkingXDirection = Direction.LEFT;
            lastWalkingXDirection = Direction.LEFT;
        }

        // if walk right key is pressed, move player to the right
        else if (Keyboard.isKeyDown(MOVE_RIGHT_KEY)) {
            moveAmountX += walkSpeed;
            facingDirection = Direction.RIGHT;
            currentWalkingXDirection = Direction.RIGHT;
            lastWalkingXDirection = Direction.RIGHT;
        }
        else {
            currentWalkingXDirection = Direction.NONE;
        }

        if (Keyboard.isKeyDown(MOVE_UP_KEY)) {
            moveAmountY -= walkSpeed;
            currentWalkingYDirection = Direction.UP;
            lastWalkingYDirection = Direction.UP;
        }
        else if (Keyboard.isKeyDown(MOVE_DOWN_KEY)) {
            moveAmountY += walkSpeed;
            currentWalkingYDirection = Direction.DOWN;
            lastWalkingYDirection = Direction.DOWN;
        }
        else {
            currentWalkingYDirection = Direction.NONE;
        }

        if ((currentWalkingXDirection == Direction.RIGHT || currentWalkingXDirection == Direction.LEFT) && currentWalkingYDirection == Direction.NONE) {
            lastWalkingYDirection = Direction.NONE;
        }

        if ((currentWalkingYDirection == Direction.UP || currentWalkingYDirection == Direction.DOWN) && currentWalkingXDirection == Direction.NONE) {
            lastWalkingXDirection = Direction.NONE;
        }

        if (Keyboard.isKeyUp(MOVE_LEFT_KEY) && Keyboard.isKeyUp(MOVE_RIGHT_KEY) && Keyboard.isKeyUp(MOVE_UP_KEY) && Keyboard.isKeyUp(MOVE_DOWN_KEY)) {
            playerState = PlayerState.STANDING;
        }
    }

       protected void updateLockedKeys() {
        if (Keyboard.isKeyUp(INTERACT_KEY) && !isLocked) {
            keyLocker.unlockKey(INTERACT_KEY);
        }

    }

    // drains at a steady rate while sprinting, and refills along a curve otherwise
    // uses how far the player ACTUALLY moved, so holding Shift against a wall doesn't drain it
    protected void updateStamina() {
        boolean moved = lastAmountMovedX != 0 || lastAmountMovedY != 0;

        if (isSprinting && moved) {
            stamina -= MAX_STAMINA / (SPRINT_DRAIN_SECONDS * Config.TARGET_FPS);
            // float math can leave a tiny crumb above 0 after 180 subtractions, so treat "almost empty" as empty
            if (stamina <= 0.0001f) {
                stamina = 0f;
                isExhausted = true;
            }
        } else {
            stamina = regenerateStamina(stamina, 1f / Config.TARGET_FPS);
            if (isExhausted && stamina >= STAMINA_RECOVER_AMOUNT) {
                isExhausted = false;
            }
        }
    }

    // The bar refills along the curve  fill(t) = (e^(k*t/T) - 1) / (e^k - 1)
    // where T is FULL_REFILL_SECONDS and k is REGEN_CURVE. It's 0 at t = 0 and exactly 1 at t = T,
    // so an empty bar always takes FULL_REFILL_SECONDS to fill, whatever the curve's shape.
    // Each frame: work backwards from the current amount to "how many seconds into the refill" it is,
    // step that forward by one frame, and read the new amount off the curve.
    // Speed depends only on how full the bar is, so stopping halfway and resting again picks up right where it left off.
    protected static float regenerateStamina(float current, float seconds) {
        if (REGEN_CURVE == 0f) {
            return Math.min(MAX_STAMINA, current + MAX_STAMINA * seconds / FULL_REFILL_SECONDS);
        }
        double k = REGEN_CURVE;
        double refillTime = FULL_REFILL_SECONDS;
        double scale = Math.exp(k) - 1;
        double fraction = current / MAX_STAMINA;

        // the inverse of fill(t): how far into the refill this amount of stamina is
        double elapsed = refillTime / k * Math.log(1 + fraction * scale);
        double next = (Math.exp(k * (elapsed + seconds) / refillTime) - 1) / scale;
        return (float) Math.min(MAX_STAMINA, next * MAX_STAMINA);
    }

    // plays a footstep for whatever the player is standing on, once per stride
    // uses how far the player ACTUALLY moved, so walking into a wall is silent
    protected void updateFootsteps() {
        float distanceMoved = (float) Math.sqrt(lastAmountMovedX * lastAmountMovedX + lastAmountMovedY * lastAmountMovedY);
        if (distanceMoved == 0) {
            footsteps.reset();
            return;
        }

        if (footsteps.addDistance(distanceMoved)) {
            // running (Shift sets walkSpeed to 5) is louder than walking -- noise is a risk the player chooses to take
            boolean isRunning = walkSpeed > 3f;
            SoundManager.play(getFootstepSound(), isRunning ? 1f : 0.6f);
        }
    }

    // the footstep sound for the tile under the player's feet (the bottom middle of their collision box)
    protected SoundEffect getFootstepSound() {
        Rectangle bounds = getBounds();
        MapTile tile = map.getTileByPosition(bounds.getX1() + bounds.getWidth() / 2f, bounds.getY2());
        Surface surface = tile != null ? tile.getSurface() : Surface.DIRT;

        switch (surface) {
            case GRASS:
                return SoundEffect.PLAYER_STEP_GRASS;
            case METAL:
                return SoundEffect.PLAYER_STEP_METAL;
            default:
                return SoundEffect.PLAYER_STEP_DIRT;
        }
    }

    // points the flashlight where the player last walked and moves it to the player
    protected void updateFlashlight() {
        // last walking directions give 8-way aim; they're null until the player first moves
        float aimX = lastWalkingXDirection != null ? lastWalkingXDirection.getVelocityX() : 0;
        float aimY = lastWalkingYDirection != null ? lastWalkingYDirection.getVelocityY() : 0;
        if (aimX == 0 && aimY == 0) {
            aimX = facingDirection.getVelocityX();
        }
        flashlight.setDirection(aimX, aimY);

        float centerX = getX() + getWidth() / 2f;
        float centerY = getY() + getHeight() / 2f;
        flashlightGlow.setPosition(centerX, centerY);
        // start the beam a little in front of the player, like it's held out in their hand
        float beamX = centerX + flashlight.getDirX() * flashlightOffset;
        float beamY = centerY + flashlight.getDirY() * flashlightOffset;
        // walking up into a wall pushes this "hand" point inside the wall, and a beam that
        // starts inside a wall shines out the other side -- so pull it back to the player's center
        if (map.blocksLightAt(beamX, beamY)) {
            beamX = centerX;
            beamY = centerY;
        }
        flashlight.setPosition(beamX, beamY);
    }

    // lights the player is carrying this frame (the map adds these to its own lights when drawing)
    public ArrayList<Light> getLights() {
        ArrayList<Light> playerLights = new ArrayList<>();
        if (isFlashlightOn()) {
            playerLights.add(flashlight);
            playerLights.add(flashlightGlow);
        }
        return playerLights;
    }

    public boolean isFlashlightOn() {
        // A switched-on flashlight keeps shining while stored, but not after dropping it.
        for (CarriableObject item : inventory) {
            if (item instanceof Flashlight && ((Flashlight) item).isOn()) return true;
        }
        return false;
    }

    public void setFlashlightOn(boolean on) {
        for (CarriableObject item : inventory) {
            if (item instanceof Flashlight) ((Flashlight) item).setOn(on);
        }
    }
    public SpotLight getFlashlight() { return flashlight; }
    // anything extra the player should do based on interactions can be handled here
    protected void handlePlayerAnimation() {
        if (playerState == PlayerState.STANDING) {
            // sets animation to a STAND animation based on which way player is facing
            this.currentAnimationName = facingDirection == Direction.RIGHT ? "STAND_RIGHT" : "STAND_LEFT";
        }
        else if (playerState == PlayerState.WALKING) {
            // sets animation to a WALK animation based on which way player is facing
            this.currentAnimationName = facingDirection == Direction.RIGHT ? "WALK_RIGHT" : "WALK_LEFT";
        }
    }

    @Override
    public void onEndCollisionCheckX(boolean hasCollided, Direction direction, GameObject entityCollidedWith) { }

    @Override
    public void onEndCollisionCheckY(boolean hasCollided, Direction direction, GameObject entityCollidedWith) { }

    public PlayerState getPlayerState() {
        return playerState;
    }

    public void setPlayerState(PlayerState playerState) {
        this.playerState = playerState;
    }

    public Direction getFacingDirection() {
        return facingDirection;
    }

    public void setFacingDirection(Direction facingDirection) {
        this.facingDirection = facingDirection;
    }

    public Rectangle getInteractionRange() {
        return new Rectangle(
                getBounds().getX1() - interactionRange,
                getBounds().getY1() - interactionRange,
                getBounds().getWidth() + (interactionRange * 2),
                getBounds().getHeight() + (interactionRange * 2));
    }

    public Key getInteractKey() { return INTERACT_KEY; }
    public Direction getCurrentWalkingXDirection() { return currentWalkingXDirection; }
    public Direction getCurrentWalkingYDirection() { return currentWalkingYDirection; }
    public Direction getLastWalkingXDirection() { return lastWalkingXDirection; }
    public Direction getLastWalkingYDirection() { return lastWalkingYDirection; }

    
    public void lock() {
        isLocked = true;
        playerState = PlayerState.STANDING;
        this.currentAnimationName = facingDirection == Direction.RIGHT ? "STAND_RIGHT" : "STAND_LEFT";
    }

    public void unlock() {
        isLocked = false;
        playerState = PlayerState.STANDING;
        this.currentAnimationName = facingDirection == Direction.RIGHT ? "STAND_RIGHT" : "STAND_LEFT";
    }

    // used by other files or scripts to force player to stand
    public void stand(Direction direction) {
        playerState = PlayerState.STANDING;
        facingDirection = direction;
        if (direction == Direction.RIGHT) {
            this.currentAnimationName = "STAND_RIGHT";
        }
        else if (direction == Direction.LEFT) {
            this.currentAnimationName = "STAND_LEFT";
        }
    }

    // used by other files or scripts to force player to walk
    public void walk(Direction direction, float speed) {
        playerState = PlayerState.WALKING;
        facingDirection = direction;
        if (direction == Direction.RIGHT) {
            this.currentAnimationName = "WALK_RIGHT";
        }
        else if (direction == Direction.LEFT) {
            this.currentAnimationName = "WALK_LEFT";
        }
        if (direction == Direction.UP) {
            moveY(-speed);
        }
        else if (direction == Direction.DOWN) {
            moveY(speed);
        }
        else if (direction == Direction.LEFT) {
            moveX(-speed);
        }
        else if (direction == Direction.RIGHT) {
            moveX(speed);
        }
    }
    
    // held item gets priority over nearby interaction scripts, so u would use ur item first
    private void interactOrDrop() {
        if (carriedObject != null) {
            dropCarriedObject();
        } else {
            map.entityInteract(this);
        }
    }

    // drop object when player is carrying one
    public boolean dropCarriedObject() {
        if (carriedObject == null || isLocked) {
            return false;
        }

        Rectangle playerBounds = getBounds();
        Rectangle itemBounds = carriedObject.getBounds();
        // gets x and y of the drop location based on which way the player is facing, and centers the item on the player's y if dropping left or right
        float boundsX = facingDirection == Direction.LEFT
                ? playerBounds.getX1() - itemBounds.getWidth()
                : playerBounds.getX2() + 1;
        float boundsY = playerBounds.getY1()
                + (playerBounds.getHeight() - itemBounds.getHeight()) / 2f;

        // place item at location with offset to the player
        float dropX = boundsX - (itemBounds.getX1() - carriedObject.getX());
        float dropY = boundsY - (itemBounds.getY1() - carriedObject.getY());

        if (!carriedObject.canDropAt(dropX, dropY)) {
            return false;
        }

        carriedObject.dropAt(dropX, dropY);
        inventory[selectedInventorySlot] = null;
        carriedObject = null;
        SoundManager.play(SoundEffect.DROP);
        return true;
    }

    // pickup objects interaction
    public boolean pickUpObject(CarriableObject object) {
        if (object == null || object.isCarried() || isLocked) return false;
        int freeSlot = -1;
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] == null) {
                freeSlot = i;
                break;
            }
        }

        // finds a slot that is empty to put the item into, doesnt pick up if it is full
        if (freeSlot == -1 || !object.pickUp(this)) return false;
        inventory[freeSlot] = object;
        object.setEquipped(false);
        // filling a previously selected empty slot must not equip it
        if (selectedInventorySlot == freeSlot) selectedInventorySlot = -1;
        SoundManager.play(object.getPickupSound());
        if (object.isInspectable()) {
            pendingPickupInspection = object;
        }
        return true;
    }

    public void decreaseHealth(int amount) {
        this.health -= amount;
    }

    public void setHealth(int amount) {
        this.health = amount;
    }

    public int getHealth() {
        return this.health;
    }

    public int getMaxHealth() 
    {
        return this.maxHealth;
    }

    public float getStamina() { return stamina; }
    public float getMaxStamina() { return MAX_STAMINA; }
    public boolean isExhausted() { return isExhausted; }

    // clank of the vent cover on the one frame the player goes from the room into a vent tile
    private void updateVentSound() {
        boolean inVent = isPlayerInVent();
        if (inVent && !wasInVent) {
            SoundManager.play(SoundEffect.VENT_ENTER);
        }
        wasInVent = inVent;
    }

    public boolean isPlayerInVent() {
        float playerCenterX =
                getX() + getWidth() / 2.0f;

        float playerCenterY =
                getY() + getHeight() / 2.0f;

        Point playerPos = map.getTileIndexByPosition(playerCenterX, playerCenterY);

        MapTile tile = map.getMapTile((int)playerPos.x, (int)playerPos.y);

        // off the edge of the map there's no tile at all, and that's definitely not a vent
        if(tile != null && tile.tileType == TileType.VENT) {
            return true;
        }
        else {
            return false;
        }
        
    }

    // Uncomment this to have game draw player's bounds to make it easier to visualize
    /*
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
        drawBounds(graphicsHandler, new Color(255, 0, 0, 100));
    }
    */
}
