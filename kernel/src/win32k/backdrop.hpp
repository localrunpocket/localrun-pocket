// Frosted glass: title bars, the taskbar and the shell's panels let a blurred wallpaper through. It is the wallpaper alone, not
// the windows in between, so that it depends on nothing that changes and a part of the screen can be composed by itself.
#pragma once
#include <algorithm>
#include <cstddef>
#include <cstdint>
#include <cstdlib>
#include <vector>

namespace pn::win32k {

class Backdrop {
public:
    // Looks at a few pixels all over the wallpaper, and blurs it again only if they changed. The last pixel is among them: a
    // picture that is being painted from the top is not taken for the whole.
    void update(const uint32_t* px, int w, int h) {
        if (!px || w <= 0 || h <= 0) return;
        uint64_t sum = 14695981039346656037ull;
        const size_t all = size_t(w) * size_t(h);
        for (size_t i = 0; i < kSamples; ++i) sum = (sum ^ (px[(all - 1) * i / (kSamples - 1)] & 0xFFFFFF)) * 1099511628211ull;
        if (w == w_ && h == h_ && sum == sum_) return;
        w_ = w, h_ = h, sum_ = sum;
        blur(px);
    }
    // n pixels of the blurred picture from (x, y) on, until the next call. Only the cells are kept: a whole picture would take as much
    // memory as the screen does.
    const uint32_t* row(int x, int y, int n) {
        const int cw = across(w_), ch = across(h_);
        const float fy = std::clamp((y + .5f) / kCell - .5f, 0.f, float(ch - 1));
        const int y0 = int(fy), y1 = std::min(y0 + 1, ch - 1);
        const float ky = fy - y0;
        line_.resize(size_t(n));
        for (int i = 0; i < n;) {
            const float fx = std::clamp((x + i + .5f) / kCell - .5f, 0.f, float(cw - 1));
            const int x0 = int(fx), x1 = std::min(x0 + 1, cw - 1);
            // Between two cells the colour changes evenly.
            const int until = std::min(n, x0 + 1 >= cw ? n : (x0 + 1) * kCell + kCell / 2 - x);
            float v[3], step[3];
            for (int c = 0; c < 3; ++c) {
                const float l = at(cells_, cw, x0, y0, c) * (1 - ky) + at(cells_, cw, x0, y1, c) * ky;
                const float r = at(cells_, cw, x1, y0, c) * (1 - ky) + at(cells_, cw, x1, y1, c) * ky;
                step[c] = (r - l) / kCell, v[c] = l + (r - l) * (fx - x0) + .5f;
            }
            const bool flat = (x + i + .5f) / kCell - .5f < 0;  // left of the first cell's middle
            const int end = std::max(i + 1, flat ? std::min(n, kCell / 2 - x) : until);
            for (; i < end; ++i) {
                line_[size_t(i)] = uint32_t(v[0]) | uint32_t(v[1]) << 8 | uint32_t(v[2]) << 16;
                if (!flat)
                    for (int c = 0; c < 3; ++c) v[c] += step[c];
            }
        }
        return line_.data();
    }
    bool fits(int w, int h) const { return !cells_.empty() && w == w_ && h == h_; }

private:
    static constexpr size_t kSamples = 509;
    static constexpr int kCell = 16;
    int w_ = 0, h_ = 0;
    uint64_t sum_ = 0;
    std::vector<float> cells_;  // three colours each
    std::vector<uint32_t> line_;

    static int across(int size) { return (size + kCell - 1) / kCell; }

    void blur(const uint32_t* px) {
        const int cw = across(w_), ch = across(h_);
        std::vector<float> a(size_t(cw) * ch * 3), b(a.size());
        for (int cy = 0; cy < ch; ++cy)
            for (int cx = 0; cx < cw; ++cx) {
                const int x1 = std::min(w_, (cx + 1) * kCell), y1 = std::min(h_, (cy + 1) * kCell);
                uint32_t s[3] = {}, n = 0;
                for (int y = cy * kCell; y < y1; ++y)
                    for (int x = cx * kCell; x < x1; ++x, ++n) {
                        const uint32_t p = px[size_t(y) * w_ + x];
                        s[0] += p & 0xFF, s[1] += p >> 8 & 0xFF, s[2] += p >> 16 & 0xFF;
                    }
                for (int c = 0; c < 3; ++c) a[(size_t(cy) * cw + cx) * 3 + c] = float(s[c]) / float(n);
            }
        for (int pass = 0; pass < 2; ++pass) {  // two boxes in each direction look like a soft lens
            box(a, b, cw, ch, 1, 0);
            box(b, a, cw, ch, 0, 1);
        }
        // Colours come through stronger and a little lighter than they are, as behind real glass.
        for (size_t i = 0; i < a.size(); i += 3) {
            const float grey = a[i] * .11f + a[i + 1] * .59f + a[i + 2] * .30f;
            for (size_t c = i; c < i + 3; ++c) a[c] = std::clamp((grey + (a[c] - grey) * 1.9f) * 1.08f, 0.f, 254.f);
        }
        cells_ = std::move(a);
    }
    static float at(const std::vector<float>& v, int cw, int x, int y, int c) { return v[(size_t(y) * cw + x) * 3 + c]; }
    static void box(const std::vector<float>& from, std::vector<float>& to, int cw, int ch, int dx, int dy) {
        constexpr int kReach = 2;
        for (int y = 0; y < ch; ++y)
            for (int x = 0; x < cw; ++x)
                for (int c = 0; c < 3; ++c) {
                    float s = 0;
                    for (int k = -kReach; k <= kReach; ++k) s += at(from, cw, std::clamp(x + k * dx, 0, cw - 1), std::clamp(y + k * dy, 0, ch - 1), c);
                    to[(size_t(y) * cw + x) * 3 + c] = s / (2 * kReach + 1);
                }
    }
};

inline uint32_t glass_mix(uint32_t s, uint32_t d, uint32_t a) {
    const uint32_t rb = ((s & 0xFF00FF) * a + (d & 0xFF00FF) * (255 - a) + 0x800080) >> 8 & 0xFF00FF;
    const uint32_t g = ((s >> 8 & 0xFF) * a + (d >> 8 & 0xFF) * (255 - a) + 0x80) >> 8 & 0xFF;
    return rb | g << 8;
}

// What was drawn on a plain face, as if that were glass: the face lets the backdrop through, text and icons do not. tint: how
// much of the face stays, of 255; shine: how much white lies on it.
inline void glass_row(uint32_t* to, const uint32_t* drawn, const uint32_t* back, int n, uint32_t face, uint32_t tint, uint32_t shine) {
    face &= 0xFFFFFF;
    for (int i = 0; i < n; ++i) {
        const uint32_t s = drawn[i] & 0xFFFFFF;
        const uint32_t behind = shine ? glass_mix(0xFFFFFF, back[i], shine) : back[i];
        uint32_t a = tint;
        if (s != face) {
            uint32_t far = 0;
            for (int sh : {0, 8, 16}) far = std::max(far, uint32_t(std::abs(int(s >> sh & 0xFF) - int(face >> sh & 0xFF))));
            a += (255 - tint) * std::min(far * 3, 255u) / 255;
        }
        to[i] = a >= 255 ? s : glass_mix(s, behind, a);
    }
}

// The light on glass: strongest at the upper edge, gone in the middle.
inline uint32_t glass_shine(int y, int top, int bottom) {
    const int half = std::max(1, (bottom - top) / 2), at = y - top;
    return at < 0 || at >= half ? 0 : uint32_t(56 * (half - at) / half);
}

}  // namespace pn::win32k
