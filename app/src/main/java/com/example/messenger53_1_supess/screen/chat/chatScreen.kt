package com.example.messenger53_1_supess.screen.chat

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.messenger53_1_supess.DataMessanger
import com.example.messenger53_1_supess.firm.FirmOutlineTextField
import com.example.messenger53_1_supess.model.Channel
import com.example.messenger53_1_supess.ui.theme.bgGrey
import com.example.messenger53_1_supess.ui.theme.bgGreyDark
import com.example.messenger53_1_supess.ui.theme.brGreyLightBorder
import com.example.messenger53_1_supess.ui.theme.btnMainGreen
import com.example.messenger53_1_supess.ui.theme.txtIcMainGrey
import com.example.messenger53_1_supess.ui.theme.txtIcMainSelected
import com.example.messenger53_1_supess.ui.theme.txtMainWhite
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(modifier: Modifier = Modifier, navController: NavHostController) {
    val viewModel = hiltViewModel<ChatViewModel>()
    val filteredChannels = viewModel.filteredChannels.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var addChannel by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val currentUser = FirebaseAuth.getInstance().currentUser
    val context = LocalContext.current

    // ОТЛАДКА: Логируем информацию о пользователе
    LaunchedEffect(Unit) {
        if (currentUser == null) {
            Log.e("CHAT_DEBUG", "❌ ОШИБКА: Пользователь НЕ авторизован!")
            Log.e("CHAT_DEBUG", "Нужно войти в аккаунт")
        } else {
            Log.d("CHAT_DEBUG", "✅ Пользователь авторизован:")
            Log.d("CHAT_DEBUG", "   ID: ${currentUser.uid}")
            Log.d("CHAT_DEBUG", "   Email: ${currentUser.email}")
            Log.d("CHAT_DEBUG", "   Имя: ${currentUser.displayName}")
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(color = bgGrey),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(bgGreyDark)
                        .padding(top = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ЧАТЫ",
                        fontSize = 25.sp,
                        color = txtMainWhite
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgGreyDark)
                        .padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FirmOutlineTextField(
                        label = "Поиск",
                        value = { query -> viewModel.setSearchQuery(query) },
                        search = true
                    )
                }
            }

            item {
                HorizontalDivider(
                    color = brGreyLightBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                )
            }

            // ОТЛАДКА: Показываем статус авторизации
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (currentUser == null) {
                        Text(
                            text = "⚠️ Вы не авторизованы",
                            color = Color.Red,
                            fontSize = 16.sp
                        )
                    } else {
                        Text(
                            text = "✅ Авторизован как: ${currentUser.email ?: currentUser.uid}",
                            color = Color.Green,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            if (filteredChannels.value.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (searchQuery.isNotEmpty())
                                    "Чаты не найдены"
                                else
                                    "Нет чатов",
                                fontSize = 18.sp,
                                color = txtIcMainGrey
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // ОТЛАДКА: Показываем количество загруженных чатов
                            Text(
                                text = "Загружено чатов: ${filteredChannels.value.size}",
                                fontSize = 12.sp,
                                color = txtIcMainGrey
                            )
                        }
                    }
                }
            } else {
                items(filteredChannels.value) { channel ->
                    Column {
                        ItemChat(
                            channel = channel,
                            onClick = {
                                navController.navigate("chat/${channel.id}")
                                DataMessanger.chatName = channel.name
                            }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            contentColor = txtMainWhite,
            containerColor = txtIcMainSelected,
            shape = CircleShape,
            modifier = modifier
                .align(alignment = Alignment.BottomEnd)
                .padding(16.dp)
                .size(50.dp),
            onClick = {
                Log.d("CHAT_DEBUG", "Нажата кнопка создания чата")
                addChannel = true
            }
        ) {
            Icon(
                imageVector = Icons.Default.Create,
                contentDescription = "Создать чат"
            )
        }
    }

    if (addChannel) {
        ModalBottomSheet(
            containerColor = bgGreyDark,
            onDismissRequest = { addChannel = false },
            sheetState = sheetState
        ) {
            AddChannelDialog(
                onAddChannel = { channelName ->
                    Log.d("CHAT_DEBUG", "Попытка создать чат: $channelName")
                    viewModel.addChannel(channelName)
                    addChannel = false
                },
                onDismiss = { addChannel = false }
            )
        }
    }
}

@Composable
fun ItemChat(
    channel: Channel,
    onClick: () -> Unit
) {
    // Получаем отформатированное время последнего сообщения
    val lastMessageTime = channel.lastMessageTime
    val formattedTime = if (lastMessageTime > 0) {
        val date = Date(lastMessageTime)
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        sdf.format(date)
    } else {
        ""
    }

    // Обрезаем последнее сообщение если оно слишком длинное
    val truncatedLastMessage = if (channel.lastMessage.length > 40) {
        channel.lastMessage.take(37) + "..."
    } else {
        channel.lastMessage
    }

    Row(
        modifier = Modifier
            .background(bgGreyDark)
            .fillMaxWidth()
            .height(85.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Аватар чата
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .size(55.dp)
                .background(txtIcMainSelected),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = channel.name.firstOrNull()?.uppercaseChar()?.toString() ?: "#",
                color = txtMainWhite,
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Информация о чате
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = channel.name,
                    fontSize = 18.sp,
                    color = txtMainWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (formattedTime.isNotEmpty()) {
                    Text(
                        text = formattedTime,
                        fontSize = 12.sp,
                        color = txtIcMainGrey,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = truncatedLastMessage,
                fontSize = 14.sp,
                color = txtIcMainGrey,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    HorizontalDivider(
        color = brGreyLightBorder,
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
    )
}

@Composable
fun AddChannelDialog(
    onAddChannel: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var channelName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .background(bgGreyDark)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Создать новый чат",
            color = txtIcMainGrey,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.padding(12.dp))

        TextField(
            colors = TextFieldDefaults.colors(
                unfocusedTextColor = txtIcMainGrey,
                unfocusedContainerColor = brGreyLightBorder,
                focusedTextColor = txtMainWhite,
                focusedContainerColor = brGreyLightBorder,
                focusedLabelColor = txtIcMainSelected,
                unfocusedLabelColor = txtIcMainSelected,
                cursorColor = txtIcMainSelected,
                focusedIndicatorColor = txtIcMainSelected
            ),
            value = channelName,
            onValueChange = { channelName = it },
            label = { Text(text = "Название чата") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        Spacer(modifier = Modifier.padding(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = onDismiss,
                modifier = Modifier.padding(horizontal = 8.dp),
                colors = btnMainGreen
            ) {
                Text(text = "Отмена")
            }

            Button(
                onClick = {
                    if (channelName.isNotBlank()) {
                        onAddChannel(channelName)
                    }
                },
                modifier = Modifier.padding(horizontal = 8.dp),
                colors = btnMainGreen,
                enabled = channelName.isNotBlank()
            ) {
                Text(text = "Создать")
            }
        }
    }
}