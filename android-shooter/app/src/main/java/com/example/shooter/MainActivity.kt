package com.example.shooter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF05070D)) {
                    GameScreen()
                }
            }
        }
    }
}

data class Player(
    val position: Offset,
    val radius: Float = 28f,
    val lives: Int = 3
)

data class Bullet(
    val id: Int,
    val position: Offset,
    val velocity: Offset,
    val radius: Float = 10f
)

data class Enemy(
    val id: Int,
    val position: Offset,
    val speed: Float,
    val radius: Float = 32f,
    val wobblePhase: Float = 0f
)

data class GameState(
    val player: Player,
    val bullets: List<Bullet> = emptyList(),
    val enemies: List<Enemy> = emptyList(),
    val score: Int = 0,
    val lives: Int = 3,
    val cooldown: Float = 0f,
    val spawnCooldown: Float = 1.5f,
    val isGameOver: Boolean = false,
    val elapsed: Float = 0f
)

private const val PLAYER_FIRE_INTERVAL = 0.25f
private const val ENEMY_SPAWN_INTERVAL = 1.5f
private const val BULLET_SPEED = 750f
private const val ENEMY_SPEED_BASE = 120f
private const val ENEMY_SPEED_VARIATION = 40f
private const val PLAYER_SPEED = 14f

@Composable
fun GameScreen() {
    var canvasSize by remember { mutableStateOf(Size.Zero) }
    var state by remember {
        mutableStateOf(
            GameState(
                player = Player(position = Offset.Zero),
                lives = 3
            )
        )
    }

    var fireAccumulator by remember { mutableStateOf(0f) }

    LaunchedEffect(canvasSize) {
        if (canvasSize == Size.Zero) return@LaunchedEffect
        var lastTime = 0L
        while (isActive) {
            val now = withFrameNanos { it }
            if (lastTime == 0L) {
                lastTime = now
                continue
            }
            val deltaSeconds = (now - lastTime) / 1_000_000_000f
            lastTime = now

            val updatedState = updateGameState(state, deltaSeconds, canvasSize)
            state = updatedState
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05070D))
            .padding(16.dp)
    ) {
        Text(
            text = if (state.isGameOver) "Game Over" else "Score: ${state.score}",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Lives: ${state.lives}",
            color = if (state.lives > 1) Color(0xFF92E3A9) else Color(0xFFFF6B6B),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 4.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 16.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(Color(0xFF0A1324))
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        if (!state.isGameOver) {
                            state = movePlayer(state, dragAmount.x, canvasSize)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        if (!state.isGameOver) {
                            val bullet = createPlayerBullet(state.player, state.bullets.size)
                            state = state.copy(
                                bullets = state.bullets + bullet,
                                cooldown = PLAYER_FIRE_INTERVAL
                            )
                        } else {
                            state = restartGame(canvasSize)
                        }
                    })
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (canvasSize == Size.Zero) {
                    canvasSize = size
                }

                drawPlayer(state.player)
                drawBullets(state.bullets)
                drawEnemies(state.enemies)

                if (state.isGameOver) {
                    drawGameOver(state)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    if (!state.isGameOver) {
                        state = movePlayer(state, -PLAYER_SPEED * 4, canvasSize)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Left")
            }
            Button(
                onClick = {
                    if (!state.isGameOver) {
                        val bullet = createPlayerBullet(state.player, state.bullets.size)
                        state = state.copy(
                            bullets = state.bullets + bullet,
                            cooldown = PLAYER_FIRE_INTERVAL
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Fire")
            }
            Button(
                onClick = {
                    if (!state.isGameOver) {
                        state = movePlayer(state, PLAYER_SPEED * 4, canvasSize)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Right")
            }
        }

        if (state.isGameOver) {
            Text(
                text = "Tap the arena to restart",
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = "Drag to move. Tap to fire.",
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun movePlayer(state: GameState, deltaX: Float, arenaSize: Size): GameState {
    val clampedWidth = arenaSize.width
    if (clampedWidth <= 0f) return state
    val player = state.player
    val newX = (player.position.x + deltaX).coerceIn(player.radius, clampedWidth - player.radius)
    val newPlayer = player.copy(position = Offset(newX, arenaSize.height - player.radius * 3))
    return state.copy(player = newPlayer)
}

private fun restartGame(arenaSize: Size): GameState {
    val startY = if (arenaSize.height == 0f) 0f else arenaSize.height - 84f
    return GameState(
        player = Player(position = Offset(arenaSize.width / 2f, startY)),
        bullets = emptyList(),
        enemies = emptyList(),
        score = 0,
        lives = 3,
        cooldown = 0f,
        spawnCooldown = ENEMY_SPAWN_INTERVAL,
        isGameOver = false,
        elapsed = 0f
    )
}

private fun updateGameState(state: GameState, delta: Float, arenaSize: Size): GameState {
    if (arenaSize == Size.Zero) return state

    var updated = state

    val playerY = arenaSize.height - updated.player.radius * 3
    if (updated.player.position == Offset.Zero || updated.elapsed == 0f) {
        updated = updated.copy(player = updated.player.copy(position = Offset(arenaSize.width / 2f, playerY)))
    }

    if (updated.isGameOver) {
        return updated
    }

    // Update cooldowns
    val cooldown = (updated.cooldown - delta).coerceAtLeast(0f)
    val spawnCooldown = (updated.spawnCooldown - delta).coerceAtLeast(0f)
    val elapsed = updated.elapsed + delta

    // Update bullets
    val movedBullets = updated.bullets
        .map { it.copy(position = it.position + it.velocity * delta) }
        .filter { it.position.y + it.radius > 0 } // keep on screen

    // Update enemies with simple sine wobble
    val movedEnemies = updated.enemies
        .map { enemy ->
            val wobble = kotlin.math.sin((elapsed + enemy.wobblePhase) * 2f) * 60f
            enemy.copy(
                position = Offset(
                    x = (enemy.position.x + wobble * delta).coerceIn(enemy.radius, arenaSize.width - enemy.radius),
                    y = enemy.position.y + enemy.speed * delta
                )
            )
        }

    // Handle collisions
    val survivingEnemies = mutableListOf<Enemy>()
    val survivingBullets = movedBullets.toMutableList()
    var scoreGain = 0
    var livesLost = 0

    for (enemy in movedEnemies) {
        var destroyed = false
        val enemyCenter = enemy.position
        val enemyRadius = enemy.radius
        val iterator = survivingBullets.listIterator()
        while (iterator.hasNext()) {
            val bullet = iterator.next()
            val distance = hypot(
                (bullet.position.x - enemyCenter.x).toDouble(),
                (bullet.position.y - enemyCenter.y).toDouble()
            ).toFloat()
            if (distance <= bullet.radius + enemyRadius) {
                iterator.remove()
                destroyed = true
                scoreGain += 10
                break
            }
        }

        if (!destroyed) {
            if (enemyCenter.y + enemyRadius >= playerY - updated.player.radius) {
                if (abs(enemyCenter.x - updated.player.position.x) <= enemyRadius + updated.player.radius) {
                    livesLost++
                } else if (enemyCenter.y > arenaSize.height) {
                    livesLost++
                }
            }
        }

        if (!destroyed && enemyCenter.y <= arenaSize.height) {
            survivingEnemies += enemy
        }
    }

    var newState = updated.copy(
        bullets = survivingBullets,
        enemies = survivingEnemies,
        score = updated.score + scoreGain,
        lives = (updated.lives - livesLost).coerceAtLeast(0),
        cooldown = cooldown,
        spawnCooldown = spawnCooldown,
        elapsed = elapsed
    )

    if (newState.spawnCooldown == 0f) {
        newState = newState.spawnEnemy(arenaSize)
    }

    if (newState.lives <= 0) {
        newState = newState.copy(isGameOver = true)
    }

    return newState
}

private fun GameState.spawnEnemy(arenaSize: Size): GameState {
    val random = Random(System.nanoTime())
    val x = random.nextFloat() * (arenaSize.width - 64f) + 32f
    val speed = ENEMY_SPEED_BASE + random.nextFloat() * ENEMY_SPEED_VARIATION
    val enemy = Enemy(
        id = if (enemies.isEmpty()) 0 else enemies.maxOf { it.id } + 1,
        position = Offset(x, 0f),
        speed = speed,
        wobblePhase = random.nextFloat() * 6.28f
    )
    return copy(
        enemies = enemies + enemy,
        spawnCooldown = ENEMY_SPAWN_INTERVAL
    )
}

private fun drawPlayer(player: Player) {
    drawCircle(
        color = Color(0xFF64B5F6),
        radius = player.radius,
        center = player.position
    )
    drawRect(
        color = Color(0xFF82E9A6),
        topLeft = Offset(player.position.x - player.radius / 2, player.position.y - player.radius * 1.6f),
        size = Size(player.radius, player.radius * 1.6f)
    )
}

private fun drawBullets(bullets: List<Bullet>) {
    bullets.forEach { bullet ->
        drawCircle(
            color = Color(0xFFFFD54F),
            radius = bullet.radius,
            center = bullet.position
        )
    }
}

private fun drawEnemies(enemies: List<Enemy>) {
    enemies.forEach { enemy ->
        drawCircle(
            color = Color(0xFFFF6B6B),
            radius = enemy.radius,
            center = enemy.position
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = enemy.radius / 2.5f,
            center = enemy.position + Offset(enemy.radius / 3, -enemy.radius / 3)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = enemy.radius / 4f,
            center = enemy.position + Offset(-enemy.radius / 4, enemy.radius / 4)
        )
    }
}

private fun drawGameOver(state: GameState) {
    drawRect(color = Color.Black.copy(alpha = 0.6f), size = size)
    val text = "Score: ${state.score}\nTap to restart"
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 56f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
        drawText(text, size.width / 2, size.height / 2, paint)
    }
}

private fun createPlayerBullet(player: Player, currentBulletCount: Int): Bullet {
    return Bullet(
        id = currentBulletCount + 1,
        position = Offset(player.position.x, player.position.y - player.radius - 12f),
        velocity = Offset(0f, -BULLET_SPEED)
    )
}

private operator fun Offset.plus(other: Offset): Offset = Offset(x + other.x, y + other.y)
private operator fun Offset.times(scalar: Float): Offset = Offset(x * scalar, y * scalar)
