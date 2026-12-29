"""Independent FSRS-6 calculation used to pin the values in CoreTest.fsrsMatchesReference."""
import math
w = (0.212,1.2931,2.3065,8.2956,6.4133,0.8334,3.0194,0.001,1.8722,0.1666,0.796,1.4835,0.0614,0.2629,1.6483,0.6014,1.8729,0.5425,0.0912,0.0658,0.1542)
D = -w[20]; F = 0.9 ** (1 / D) - 1
R = lambda s, t: (1 + F * t / s) ** D
d0 = lambda g: w[4] - math.e ** (w[5] * (g - 1)) + 1
nd = lambda d, g: min(10, max(1, w[7] * d0(4) + (1 - w[7]) * (d + (10 - d) * -(w[6] * (g - 3)) / 9)))
good = lambda s, d, r: s * (1 + math.e ** w[8] * (11 - d) * s ** -w[9] * (math.e ** ((1 - r) * w[10]) - 1))
lapse = lambda s, d, r: min(w[11] * d ** -w[12] * ((s + 1) ** w[13] - 1) * math.e ** ((1 - r) * w[14]), s / math.e ** (w[17] * w[18]))
s1, d1 = w[2], d0(3); s2, d2 = good(s1, d1, R(s1, 2)), nd(d1, 3); s3 = lapse(s2, d2, R(s2, 10))
print("d1", d1, "\nREF_GOOD", s2, "\nREF_LAPSE", s3)
