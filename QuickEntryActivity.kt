package ru.finansy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import ru.finansy.app.data.FinanceRepository
import ru.finansy.app.data.TransactionType
import ru.finansy.app.ui.AddTransactionDialog
import ru.finansy.app.ui.theme.FinansyTheme

class QuickEntryActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialType = TransactionType.fromKey(intent.getStringExtra(EXTRA_TYPE))
        val repo = FinanceRepository(this)

        setContent {
            val widgetTheme by repo.widgetTheme.collectAsState()
            FinansyTheme(mode = widgetTheme) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { finish() },
                    contentAlignment = Alignment.Center
                ) {
                    AddTransactionDialog(
                        initialType = initialType,
                        onDismiss = { finish() },
                        onSave = { type, title, amount ->
                            repo.addTransaction(type, title, amount)
                            finish()
                        }
                    )
                }
            }
        }
    }

    companion object {
        const val EXTRA_TYPE = "extra_tx_type"
    }
}
