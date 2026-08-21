export interface PostResponse {
  id: string
  authorId: string
  authorName: string
  content: string
  mediaUrls: string[]
  likeCount: number
  commentCount: number
  likedByMe: boolean
  savedByMe: boolean
  followingAuthor: boolean
  createdAt: string
}

export interface CommentResponse {
  id: string
  authorId: string
  authorName: string
  content: string
  createdAt: string
}

export interface PageResponse<T> {
  content: T[]
  totalPages: number
  totalElements: number
  number: number
  last: boolean
}

export interface GroupResponse {
  id: string
  name: string
  description: string
  ownerId: string
  memberCount: number
  createdAt: string
}

export interface ChatMessageResponse {
  id: string
  chatRoomId: string
  senderId: string
  senderName: string
  content: string
  sentAt: string
}

export interface StudyRoomResponse {
  id: string
  groupId: string | null
  title: string
  scheduledAt: string | null
  jitsiRoomName: string
}

export interface AiChatResponse {
  answer: string
  relatedPostIds: string[]
}

export interface BroadcastAlertPayload {
  title: string
  message: string
  sentAt: string
}

export interface FollowStatusResponse {
  following: boolean
  followerCount: number
  followingCount: number
}
