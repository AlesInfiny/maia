import type { GetOrderByIdResponse, PostOrderRequest } from '@/system-common/generated/api-client'
import { ordersApi } from '@/system-common/api-client'
import { UnknownError } from '@/system-common/error-handler/custom-error'

/**
 * 注文を新規作成します。
 * 返された注文 ID をもとに `ordering/done/:orderId` へ遷移することを想定しています。
 * @param fullName - 注文者の氏名
 * @param postalCode - 郵便番号
 * @param todofuken - 都道府県
 * @param shikuchoson - 市区町村
 * @param azanaAndOthers - 番地・建物名などその他住所
 * @returns 成功した注文の注文 ID
 * @throws {UnknownError} 注文作成 API が返した Location ヘッダーから注文 ID を取得できない場合
 * @example
 * const orderId = await postOrder(
 *   '山田 太郎',
 *   '1000001',
 *   '東京都',
 *   '千代田区千代田',
 *   '1-1-1 皇居前'
 * )
 * // → 生成された注文 ID を返す
 */
export async function postOrder(
  fullName: string,
  postalCode: string,
  todofuken: string,
  shikuchoson: string,
  azanaAndOthers: string,
): Promise<string> {
  const postOrderInput: PostOrderRequest = {
    fullName,
    postalCode,
    todofuken,
    shikuchoson,
    azanaAndOthers,
  }
  const postOrderResponse = await ordersApi().postOrder(postOrderInput)
  return extractOrderId(postOrderResponse.headers.location)
}

/**
 * 注文作成 API が返した Location ヘッダーから注文 ID を取り出します。
 * Location ヘッダーが `…/orders/{注文 ID}` の形式でない場合は、
 * 不正な注文 ID のまま後続の処理が進まないよう、ヘッダーの値を含めた例外を送出します。
 * @param location - Location ヘッダーの値
 * @returns 注文 ID
 * @throws {UnknownError} Location ヘッダーが存在しない、 URL として解釈できない、または注文 ID を含まない場合
 */
function extractOrderId(location: unknown): string {
  if (typeof location !== 'string' || location.trim() === '') {
    throw new UnknownError(
      `注文作成 API のレスポンスに Location ヘッダーが含まれていません。 Location: ${String(location)}`,
    )
  }
  let url: URL
  try {
    // 相対 URL が返された場合も解釈できるよう、アプリケーションのオリジンを基準にします。
    url = new URL(location, window.location.origin)
  } catch (error) {
    throw new UnknownError(
      `注文作成 API が返した Location ヘッダーを URL として解釈できません。 Location: ${location}`,
      error instanceof Error ? error : undefined,
    )
  }
  const orderId = /\/orders\/([^/]+)$/.exec(url.pathname)?.[1]
  if (orderId === undefined) {
    throw new UnknownError(
      `注文作成 API が返した Location ヘッダーから注文 ID を取得できません。 Location: ${location}`,
    )
  }
  return orderId
}

/**
 * 注文 ID を指定して注文情報を取得します。
 * @param orderId - 取得対象の注文 ID
 * @returns 注文情報 (`GetOrderByIdResponse`)
 * @example
 * const order = await getOrder('order-id')
 * console.log(order.fullName) // 注文者の名前
 */
export async function getOrder(orderId: string): Promise<GetOrderByIdResponse> {
  const orderResultResponse = await ordersApi().getOrderById(orderId)
  return orderResultResponse.data
}
