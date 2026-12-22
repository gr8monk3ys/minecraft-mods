# Changelog

## 0.1.0 (unreleased)

### Added

- Campfires, soul campfires and smokers keep a seasoning score for each food group and cook that group faster as it rises.
- Seasoned food gives more saturation and says how well seasoned it is.
- Rain strips a lit campfire's seasoning, and breaking a cooker resets it.
- Game rules `seasoned:seasoning` and `seasoned:rain_strips_campfires`.

### Fixed

- A comparator behind a seasoned campfire reads 0 while `seasoned:seasoning` is off, and follows the rule at once when it changes.
