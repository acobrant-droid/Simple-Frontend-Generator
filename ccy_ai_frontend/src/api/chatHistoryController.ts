// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** 首次加载最新对话历史 GET /chatHistory/latest */
export async function listLatestChatHistory(
  params: { appId: number; limit?: number },
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseListChatHistory>('/chatHistory/latest', {
    method: 'GET',
    params: {
      limit: '10',
      ...params,
    },
    ...(options || {}),
  })
}

/** 游标加载更多对话历史 GET /chatHistory/before */
export async function listChatHistoryBefore(
  params: { appId: number; cursorId: number; limit?: number },
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseListChatHistory>('/chatHistory/before', {
    method: 'GET',
    params: {
      limit: '10',
      ...params,
    },
    ...(options || {}),
  })
}

/** 管理员分页查看所有对话历史 POST /chatHistory/admin/list/page */
export async function listAllChatHistoryByPageForAdmin(
  body: API.ChatHistoryQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePageChatHistory>('/chatHistory/admin/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
