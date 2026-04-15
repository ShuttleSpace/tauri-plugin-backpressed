// swift-tools-version: 5.9
import PackageDescription

let package = Package(
  name: "BackpressedPlugin",
  products: [
    .library(name: "BackpressedPlugin", type: .static, targets: ["BackpressedPlugin"]),
  ],
  dependencies: [
    .package(url: "https://github.com/tauri-apps/tauri.git", from: "2.0.0")
  ],
  targets: [
    .target(
      name: "BackpressedPlugin",
      dependencies: [
        .product(name: "Tauri", package: "tauri")
      ],
      path: "Sources"
    )
  ]
)
