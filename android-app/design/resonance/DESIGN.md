---
name: Resonance
colors:
  surface: '#f9f9ff'
  surface-dim: '#cfdaf2'
  surface-bright: '#f9f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f0f3ff'
  surface-container: '#e7eeff'
  surface-container-high: '#dee8ff'
  surface-container-highest: '#d8e3fb'
  on-surface: '#111c2d'
  on-surface-variant: '#40484c'
  inverse-surface: '#263143'
  inverse-on-surface: '#ecf1ff'
  outline: '#70787d'
  outline-variant: '#bfc8cd'
  surface-tint: '#1e667f'
  primary: '#004357'
  on-primary: '#ffffff'
  primary-container: '#0d5c75'
  on-primary-container: '#93d3ef'
  inverse-primary: '#90cfec'
  secondary: '#006b5f'
  on-secondary: '#ffffff'
  secondary-container: '#62fae3'
  on-secondary-container: '#007165'
  tertiary: '#363f44'
  on-tertiary: '#ffffff'
  tertiary-container: '#4d565b'
  on-tertiary-container: '#c2cbd1'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#bde9ff'
  primary-fixed-dim: '#90cfec'
  on-primary-fixed: '#001f2a'
  on-primary-fixed-variant: '#004d64'
  secondary-fixed: '#62fae3'
  secondary-fixed-dim: '#3cddc7'
  on-secondary-fixed: '#00201c'
  on-secondary-fixed-variant: '#005047'
  tertiary-fixed: '#dbe4ea'
  tertiary-fixed-dim: '#bfc8ce'
  on-tertiary-fixed: '#141d21'
  on-tertiary-fixed-variant: '#3f484d'
  background: '#f9f9ff'
  on-background: '#111c2d'
  surface-variant: '#d8e3fb'
typography:
  headline-lg:
    fontFamily: Atkinson Hyperlegible Next
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Atkinson Hyperlegible Next
    fontSize: 26px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Atkinson Hyperlegible Next
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
  body-lg:
    fontFamily: Atkinson Hyperlegible Next
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
  body-md:
    fontFamily: Atkinson Hyperlegible Next
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-caps:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '700'
    lineHeight: 16px
    letterSpacing: 0.05em
  button-text:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 20px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 8px
  container-margin: 20px
  gutter: 16px
  stack-sm: 8px
  stack-md: 16px
  stack-lg: 32px
  touch-target-min: 48px
---

## Brand & Style
The design system is built on a foundation of **Empathetic Minimalism**. It prioritizes clarity and calm for hearing-impaired users who may experience sensory fatigue from over-stimulating interfaces. The brand personality is supportive, innovative, and deeply user-centric, aiming to evoke a sense of quiet confidence and reliability.

The visual style utilizes a refined **Corporate Modern** approach with subtle **Tonal Layering**. It avoids unnecessary decorative elements, focusing instead on high-quality typography and intentional whitespace to reduce cognitive load. The aesthetic is clean and professional, ensuring the technology feels like a dependable tool rather than a novelty.

## Colors
The palette centers on **Deep Teal** (#0D5C75) for primary actions and brand presence, chosen for its professional and trust-inspiring qualities. A vibrant **Mint Secondary** (#2DD4BF) is used sparingly for success states and accent highlights to maintain a fresh, modern feel.

The background system relies on a "Soft Slate" neutral scale to ensure text contrast meets WCAG AAA standards where possible, and never less than AA. The `tertiary_color` serves as a high-contrast background for surface cards, ensuring a clear distinction between the canvas and interactive elements without relying on heavy shadows.

## Typography
This design system utilizes **Atkinson Hyperlegible Next** as the primary typeface. Specifically designed for maximum readability, its distinct character shapes are critical for users who rely heavily on visual cues. 

**Plus Jakarta Sans** is introduced for labels and UI metadata to provide a slightly softer, contemporary feel to functional elements. Line heights are intentionally generous (1.5x for body text) to prevent "crowding" of information, which is essential for reducing cognitive strain during long reading sessions or real-time transcription viewing.

## Layout & Spacing
The layout follows a **Fluid Grid** model optimized for mobile-first interaction. A standard 4-column grid is used for mobile devices with 20px outer margins to ensure content doesn't feel cramped against the screen edges.

Vertical rhythm is strictly maintained using an 8px base unit. To support accessibility, the "touch-target-min" is strictly enforced at 48px for all interactive elements. Spacing between disparate content blocks is generous (`stack-lg`) to create a clear visual hierarchy and allow the user's eye to rest.

## Elevation & Depth
Elevation is communicated through **Tonal Layers** and **Low-Contrast Outlines** rather than aggressive shadows. This keeps the interface feeling light and accessible.

- **Level 0 (Background):** Solid white or very light blue-tinted grey.
- **Level 1 (Cards/Surfaces):** White background with a 1px border in a soft neutral (#E2E8F0).
- **Level 2 (Active/Floating):** A very soft, highly diffused ambient shadow (0px 4px 20px rgba(13, 92, 117, 0.08)) is used to indicate elements that are temporarily overlaying the main content, such as bottom sheets or modals.

This approach ensures that depth is perceived through structure rather than visual noise.

## Shapes
The shape language uses **Rounded** (0.5rem) corners for standard components like input fields and small cards. This level of roundness strikes a balance between professional precision and approachable warmth. Large containers and main buttons use `rounded-lg` (1rem) to feel more inviting and comfortable to the touch.

## Components
### Buttons
Buttons use a "Solid + Heavy" style. Primary buttons are Deep Teal with white text, featuring 1rem corner radius and 56px height for easy tapping. Secondary buttons use a thick 2px outline and a clear icon prefix to aid quick recognition.

### Input Fields
Inputs are framed by a 1px solid border. When focused, the border thickens to 2px in Deep Teal, accompanied by a soft outer glow. Labels always remain visible (no floating labels that disappear) to assist users with short-term memory or cognitive processing.

### Chips & Indicators
Chips are used for categories or status. They feature a "Pill-shaped" (rounded-xl) geometry and use high-contrast text-on-tinted-background combinations (e.g., dark teal text on light teal background).

### Transcription Cards
A specific component for this app: transcription text is housed in large-format cards with high line-height and specific "Speaker ID" color-coded tags on the left margin, ensuring the user can easily track conversation flow visually.

### Icons
Icons must be "Line-Weight Balanced," using a 2px stroke width to match the typography's weight. They are always accompanied by text labels to ensure no ambiguity in functionality.