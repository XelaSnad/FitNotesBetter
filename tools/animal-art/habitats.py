"""Backdrops, 360 x 260, with the ground at y = 231."""
from first_set import P, L, E, grad, bg as first_bg
H = ['forest', 'ice', 'bamboo', 'savanna', 'ocean', 'jungle', 'river', 'park', 'snow', 'farm', 'desert', 'reef', 'icewater', 'beach', 'city']


def cloud(x, y, c='#FFFFFFCC', s=1):
    return E(x, y, 24 * s, 9 * s, c) + E(x - 8 * s, y - 7 * s, 12 * s, 10 * s, c) + E(x + 9 * s, y - 5 * s, 10 * s, 8 * s, c)


def habitat(k):
    def sky(a, b):
        return grad('g' + k, a, b) + f'<rect width="360" height="260" fill="url(#g{k})"/>'
    if k == 'park':
        tree = lambda x, y, r, c, d: P(f'M{x-4} {y} H{x+4} V{y+r*2.2} H{x-4}Z', '#A9794F') + E(x, y, r, r * 1.1, c) + E(x - r * .5, y + r * .4, r * .7, r * .7, c) + E(x + r * .5, y + r * .4, r * .7, r * .7, d)
        return (sky('#CBE9F7', '#F0FAF3') + cloud(80, 44) + cloud(292, 62, s=.8) + P('M0 170 C80 146 150 160 200 166 C260 148 320 152 360 164 V260 H0Z', '#B4DDA0')
                + tree(36, 124, 26, '#8CC77C', '#79B86B') + tree(326, 132, 24, '#8CC77C', '#79B86B') + P('M0 200 C100 186 260 190 360 202 V260 H0Z', '#93CC7F') + P('M0 230 C120 220 250 224 360 232 V260 H0Z', '#7FBD6C')
                + ''.join(E(x, y, 3, 3, c) for x, y, c in [(28, 222, '#FFF'), (40, 240, '#F9D45C'), (318, 224, '#F9D45C'), (336, 242, '#FFF'), (300, 246, '#FFF')]))
    if k == 'snow':
        pine = lambda x, y, s, c: P(f'M{x} {y} L{x+22*s} {y+40*s} H{x+12*s} L{x+30*s} {y+74*s} H{x-30*s} L{x-12*s} {y+40*s} H{x-22*s}Z', c) + P(f'M{x} {y} L{x+11*s} {y+20*s} L{x+3*s} {y+16*s} L{x-4*s} {y+22*s} L{x-11*s} {y+20*s}Z', '#FFFFFF')
        return (sky('#C5DCF0', '#EEF5FB') + P('M0 184 C100 160 260 164 360 182 V260 H0Z', '#DCEAF5') + pine(34, 92, 1.2, '#7FA9A6') + pine(84, 118, .8, '#9CC0BE') + pine(326, 86, 1.25, '#7FA9A6') + pine(280, 120, .75, '#9CC0BE')
                + P('M0 204 C100 192 260 194 360 206 V260 H0Z', '#F8FBFE') + P('M0 236 C120 226 250 230 360 238 V260 H0Z', '#E1ECF6') + ''.join(E(x, y, 2.6, 2.6, '#FFFFFF') for x, y in [(60, 40), (118, 70), (20, 66), (210, 34), (250, 76), (300, 40), (344, 66), (160, 22)]))
    if k == 'farm':
        return (sky('#CDEAF6', '#F7FAE6') + cloud(200, 40, s=.9) + E(306, 54, 20, 20, '#FFE08A') + P('M0 168 C90 146 240 150 360 166 V260 H0Z', '#BFDD8C')
                + P('M18 118 L48 96 L78 118 V170 H18Z', '#D9574C') + P('M12 120 L48 92 L84 120 L80 126 L48 101 L16 126Z', '#A93E37') + P('M38 140 H58 V170 H38Z', '#F7E9DD') + L('M38 140 L58 170 M58 140 L38 170', '#D9574C', 2.4)
                + P('M0 200 C100 186 260 190 360 202 V260 H0Z', '#A3CC6B') + L('M250 166 V196 M280 166 V197 M310 167 V198 M340 168 V200 M238 174 H360 M238 186 H360', '#F7F1E4', 5) + P('M0 230 C120 220 250 224 360 232 V260 H0Z', '#8DBB57'))
    if k == 'desert':
        cactus = lambda x, y, s: L(f'M{x} {y} V{y+70*s} M{x} {y+40*s} H{x-16*s} V{y+20*s} M{x} {y+48*s} H{x+16*s} V{y+30*s}', '#7DAE6A', 10 * s)
        return (sky('#FFDDB0', '#FFF4DE') + E(74, 74, 26, 26, '#FFF8E6') + P('M196 176 V122 H214 V112 H270 V124 H288 V176Z', '#E8A873') + P('M250 176 V112 H270 V124 H288 V176Z', '#D8925C')
                + P('M0 174 C80 150 170 164 230 172 C290 160 330 162 360 170 V260 H0Z', '#F3C98B') + cactus(38, 128, 1) + cactus(330, 136, .8) + P('M0 206 C100 192 260 196 360 208 V260 H0Z', '#EBB56C') + P('M0 234 C120 224 250 228 360 236 V260 H0Z', '#DDA157'))
    if k in ('reef', 'icewater'):
        ice = k == 'icewater'
        s = sky('#BDE6F2', '#4E9CC4') if ice else sky('#9BDDF0', '#2F86B8')
        s += P('M60 0 H110 L70 260 H-10Z', '#FFFFFF22') + P('M190 0 H220 L230 260 H170Z', '#FFFFFF1C') + P('M290 0 H350 L400 260 H320Z', '#FFFFFF22')
        s += ''.join(E(x, y, r, r, '#FFFFFF66') for x, y, r in [(40, 70, 4), (50, 52, 2.6), (320, 60, 5), (308, 42, 3), (334, 88, 2.6), (180, 24, 3)])
        if ice:
            return s + P('M0 0 H360 V16 L330 40 L300 20 L262 34 L230 14 L180 26 L130 12 L96 38 L60 18 L26 34 L0 20Z', '#F4FBFF') + P('M96 38 L60 18 L72 0 H112Z M330 40 L300 20 L310 0 H346Z', '#D3EAF5') + P('M0 236 C100 222 260 226 360 238 V260 H0Z', '#3C82AB')
        weed = lambda x, h, c: L(f'M{x} 250 C{x-14} {250-h*.3} {x+14} {250-h*.6} {x} {250-h}', c, 7)
        return (s + weed(24, 90, '#2F9E86') + weed(40, 62, '#49B79A') + weed(336, 84, '#2F9E86') + weed(320, 54, '#49B79A') + P('M0 236 C100 220 260 226 360 238 V260 H0Z', '#EBD6A0')
                + L('M74 244 V216 M74 230 L62 218 M74 226 L86 214', '#F0756B', 6) + L('M288 246 V222 M288 234 L278 224 M288 232 L300 218', '#F59BB0', 6))
    if k == 'beach':
        return (sky('#BFE6F6', '#F2FAF6') + cloud(76, 46) + E(300, 52, 20, 20, '#FFE79B') + P('M0 148 H360 V210 H0Z', '#5DB7D4') + L('M30 164 H80 M270 160 H330 M296 172 H322', '#BFE7F1', 3.5)
                + P('M0 190 Q30 182 60 190 T120 190 T180 190 T240 190 T300 190 T360 190 V260 H0Z', '#FFFFFF') + P('M0 198 Q30 190 60 198 T120 198 T180 198 T240 198 T300 198 T360 198 V260 H0Z', '#F4DDA6') + P('M0 236 C120 226 250 230 360 238 V260 H0Z', '#E8CB8B'))
    if k == 'city':
        def tower(x, w, y, c, win):
            return P(f'M{x} {y} H{x+w} V240 H{x}Z', c) + ''.join(P(f'M{x+i} {j} h5 v7 h-5Z', win) for i in range(6, w - 8, 12) for j in range(y + 10, 196, 16))
        return (sky('#F9B99A', '#FFE9CF') + E(180, 100, 58, 58, '#FFD9A8') + tower(0, 44, 92, '#C98F8B', '#FFE3B0') + tower(50, 34, 62, '#D9A398', '#FFF0CC') + tower(276, 36, 76, '#D9A398', '#FFF0CC') + tower(318, 42, 50, '#C98F8B', '#FFE3B0') + P('M336 50 L339 22 L342 50Z', '#C98F8B')
                + P('M0 206 C100 198 260 198 360 206 V260 H0Z', '#8E8796') + P('M0 232 C120 224 250 226 360 234 V260 H0Z', '#7A7383'))
    return first_bg(k)
