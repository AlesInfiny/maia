import { describe, it, expect, vi, beforeEach } from 'vitest'
import { UnknownError } from '@/system-common/error-handler/custom-error'
import { postOrder } from '../ordering-service'

const { postOrderMock } = vi.hoisted(() => ({
  postOrderMock: vi.fn(),
}))

vi.mock('@/system-common/api-client', () => ({
  ordersApi: () => ({
    postOrder: postOrderMock,
  }),
}))

/**
 * 注文作成 API が指定した Location ヘッダーを返すようにモックします。
 * @param location Location ヘッダーの値。
 */
function useLocationHeader(location: unknown) {
  postOrderMock.mockResolvedValue({ headers: { location } })
}

/**
 * 決まったお届け先で注文を作成します。
 * @returns 注文 ID 。
 */
function postSampleOrder(): Promise<string> {
  return postOrder('山田 太郎', '1000001', '東京都', '千代田区千代田', '1-1-1')
}

describe('postOrder', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('Location ヘッダーの絶対 URL から注文 ID を取り出す', async () => {
    useLocationHeader('http://localhost:5173/api/orders/123')

    await expect(postSampleOrder()).resolves.toBe('123')
  })

  it('Location ヘッダーの相対 URL から注文 ID を取り出す', async () => {
    useLocationHeader('/api/orders/order-id')

    await expect(postSampleOrder()).resolves.toBe('order-id')
  })

  it.each([
    ['存在しない', undefined],
    ['空文字', ''],
    ['空白のみ', '   '],
  ])('Location ヘッダーが%s場合は UnknownError を送出する', async (_, location) => {
    useLocationHeader(location)

    await expect(postSampleOrder()).rejects.toThrow(UnknownError)
  })

  it('Location ヘッダーが URL として解釈できない場合は UnknownError を送出する', async () => {
    useLocationHeader('http://')

    await expect(postSampleOrder()).rejects.toThrow(UnknownError)
  })

  it.each([
    ['末尾がスラッシュで注文 ID が空', 'http://localhost/api/orders/'],
    ['注文のパスでない', 'http://localhost/api/baskets/123'],
    ['パスがない', 'http://localhost'],
  ])('Location ヘッダーの%sの場合は値を含めた UnknownError を送出する', async (_, location) => {
    useLocationHeader(location)

    const result = postSampleOrder()

    await expect(result).rejects.toThrow(UnknownError)
    await expect(result).rejects.toThrow(location)
  })
})
