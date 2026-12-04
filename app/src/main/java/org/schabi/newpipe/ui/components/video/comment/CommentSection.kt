package org.schabi.newpipe.ui.components.video.comment

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.schabi.newpipe.R
import org.schabi.newpipe.error.ErrorInfo
import org.schabi.newpipe.error.UserAction
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.comments.CommentsInfoItem
import org.schabi.newpipe.extractor.stream.Description
import org.schabi.newpipe.ui.components.common.ErrorPanel
import org.schabi.newpipe.ui.components.common.LazyColumnThemedScrollbar
import org.schabi.newpipe.ui.components.common.LoadingIndicator
import org.schabi.newpipe.ui.emptystate.EmptyStateComposable
import org.schabi.newpipe.ui.emptystate.EmptyStateSpec
import org.schabi.newpipe.ui.theme.AppTheme
import org.schabi.newpipe.util.text.InternalUrlsHandler
import org.schabi.newpipe.viewmodels.CommentsViewModel
import org.schabi.newpipe.viewmodels.util.Resource

@Composable
fun CommentSection(
    commentsViewModel: CommentsViewModel = viewModel(),
    onScrollToPlayer: () -> Unit = {}
) {
    val state by commentsViewModel.uiState.collectAsStateWithLifecycle()
    CommentSection(state, commentsViewModel.comments, onScrollToPlayer)
}

@Composable
private fun CommentSection(
    uiState: Resource<CommentInfo>,
    commentsFlow: Flow<PagingData<CommentsInfoItem>>,
    onScrollToPlayer: () -> Unit = {}
) {
    val context = LocalContext.current
    val commentInfo = (uiState as? Resource.Success)?.data
    val onScrollToPlayerState = rememberUpdatedState(onScrollToPlayer)
    val onTimestampClick: ((Int) -> Unit)? = remember(commentInfo?.serviceId, commentInfo?.url) {
        if (commentInfo == null) return@remember null
        runCatching { NewPipe.getService(commentInfo.serviceId) }.getOrNull()
            ?.let { service ->
                { seconds: Int ->
                    InternalUrlsHandler.playOnPopup(context, commentInfo.url, service, seconds)
                    onScrollToPlayerState.value()
                }
            }
    }
    val comments = commentsFlow.collectAsLazyPagingItems()
    val nestedScrollInterop = rememberNestedScrollInteropConnection()
    val state = rememberLazyListState()

    LazyColumnThemedScrollbar(state = state) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollInterop),
            state = state
        ) {
            when (uiState) {
                is Resource.Loading -> {
                    item {
                        LoadingIndicator(modifier = Modifier.padding(top = 8.dp))
                    }
                }

                is Resource.Success -> {
                    val count = uiState.data.commentCount

                    if (uiState.data.isCommentsDisabled) {
                        item {
                            EmptyStateComposable(
                                spec = EmptyStateSpec.DisabledComments,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 128.dp)
                            )
                        }
                    } else if (count == 0) {
                        item {
                            EmptyStateComposable(
                                spec = EmptyStateSpec.NoComments,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 128.dp)
                            )
                        }
                    } else {
                        if (count >= 0) {
                            item {
                                Text(
                                    modifier = Modifier
                                        .padding(start = 12.dp, end = 12.dp, bottom = 4.dp),
                                    text = pluralStringResource(R.plurals.comments, count, count),
                                    maxLines = 1,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        when (val refresh = comments.loadState.refresh) {
                            is LoadState.Loading -> {
                                item {
                                    LoadingIndicator(modifier = Modifier.padding(top = 8.dp))
                                }
                            }

                            is LoadState.Error -> {
                                val errorInfo = ErrorInfo(
                                    throwable = refresh.error,
                                    userAction = UserAction.REQUESTED_COMMENTS,
                                    request = "comments"
                                )

                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                    ) {
                                        ErrorPanel(
                                            errorInfo = errorInfo,
                                            onRetry = { comments.retry() },
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                            }

                            else -> {
                                if (comments.itemCount == 0) {
                                    item {
                                        EmptyStateComposable(
                                            spec = EmptyStateSpec.NoComments,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 128.dp)
                                        )
                                    }
                                } else {
                                    items(comments.itemCount) {
                                        Comment(
                                            comment = comments[it]!!,
                                            onCommentAuthorOpened = {},
                                            onTimestampClick = onTimestampClick
                                        )
                                    }

                                    // handle append (next page) errors
                                    when (comments.loadState.append) {
                                        is LoadState.Error -> {
                                            item {
                                                ErrorPanel(
                                                    errorInfo = ErrorInfo(
                                                        throwable = (comments.loadState.append as LoadState.Error).error,
                                                        userAction = UserAction.REQUESTED_COMMENTS,
                                                        request = "comments"
                                                    ),
                                                    onRetry = { comments.retry() },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }

                                        // show loading indicator while appending
                                        is LoadState.Loading -> {
                                            item {
                                                LoadingIndicator(
                                                    modifier = Modifier.padding(
                                                        top = 8.dp,
                                                        bottom = 8.dp
                                                    )
                                                )
                                            }
                                        }

                                        else -> {}
                                    }
                                }
                            }
                        }
                    }
                }

                is Resource.Error -> {
                    val errorInfo = ErrorInfo(
                        throwable = uiState.throwable,
                        userAction = UserAction.REQUESTED_COMMENTS,
                        request = "comments"
                    )
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorPanel(
                                errorInfo = errorInfo,
                                onRetry = { comments.retry() },
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Light mode", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CommentSectionLoadingPreview() {
    AppTheme {
        Surface {
            CommentSection(uiState = Resource.Loading, commentsFlow = flowOf())
        }
    }
}

@Preview(name = "Light mode", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CommentSectionSuccessPreview() {
    val comments = listOf(
        CommentsInfoItem(
            commentText = Description(
                "Comment 1\n\nThis line should be hidden by default.",
                Description.Type.PLAIN_TEXT
            ),
            uploaderName = "Test",
            replies = Page(""),
            replyCount = 10
        )
    ) + (2..10).map {
        CommentsInfoItem(
            commentText = Description("Comment $it", Description.Type.PLAIN_TEXT),
            uploaderName = "Test"
        )
    }

    AppTheme {
        Surface {
            CommentSection(
                uiState = Resource.Success(
                    CommentInfo(
                        serviceId = 1,
                        url = "",
                        comments = comments,
                        nextPage = null,
                        commentCount = 10,
                        isCommentsDisabled = false
                    )
                ),
                commentsFlow = flowOf(PagingData.from(comments))
            )
        }
    }
}

@Preview(name = "Light mode", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark mode", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CommentSectionErrorPreview() {
    AppTheme {
        Surface {
            CommentSection(uiState = Resource.Error(RuntimeException()), commentsFlow = flowOf())
        }
    }
}
