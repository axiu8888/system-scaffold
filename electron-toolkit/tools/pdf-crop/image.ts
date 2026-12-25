/** 图片辅助：把图片 Buffer 加载为 @napi-rs/canvas 可绘制的 Image */
import { loadImage, type Image } from '@napi-rs/canvas'

export async function imageFromBuffer(buffer: Buffer): Promise<Image> {
  return loadImage(buffer)
}
