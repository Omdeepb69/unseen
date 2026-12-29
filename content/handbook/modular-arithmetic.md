---
id: modular-arithmetic
title: Modular arithmetic
group: Mathematics
when: The true answer is astronomically large and only its remainder is wanted, or conditions are given as remainders.
concepts: [modular, number-theory, advanced-number-theory, combinatorics]
tier: interview
time: O(log b) per power or inverse, O(n) for factorial tables
space: O(1), O(n) with tables
---
# Signals
- "Return the answer modulo 1,000,000,007"
- "The last digits of", or a power with a huge exponent
- Counting arrangements for n up to 100,000 and more
- "If the answer is P/Q, print P · Q⁻¹"
- Things that repeat with different periods: clocks, wheels, schedules

# Reasoning
A number is a multiple of m plus its remainder. In sums, differences and products the multiples of m stay multiples of m, so you may drop them at every step and numbers stay small. Powers take log b steps by squaring. Division is different: replace it by multiplication with an inverse, which exists exactly when the divisor and m share no factor.

# Invariant
Every stored value is between 0 and m − 1 and has the same remainder as the true value. In fast power, result · aᵇ always has the remainder of the answer.

# Python
```python
MOD = 1_000_000_007

def power(a, b, m):
    """What pow(a, b, m) does, for b >= 0."""
    result, a = 1 % m, a % m
    while b:
        if b & 1:
            result = result * a % m
        a = a * a % m
        b >>= 1
    return result

def ext_gcd(a, b):
    """g, x, y with a*x + b*y == g == gcd(a, b)."""
    x0, y0, x1, y1 = 1, 0, 0, 1
    while b:
        q = a // b
        a, b = b, a - q * b
        x0, x1 = x1, x0 - q * x1
        y0, y1 = y1, y0 - q * y1
    return a, x0, y0

class Binomials:
    """C(n, k) modulo a prime, for 0 <= n <= top < MOD."""

    def __init__(self, top):
        self.f = [1] * (top + 1)
        for i in range(1, top + 1):
            self.f[i] = self.f[i - 1] * i % MOD
        self.g = [1] * (top + 1)
        self.g[top] = pow(self.f[top], -1, MOD)
        for i in range(top, 0, -1):
            self.g[i - 1] = self.g[i] * i % MOD

    def choose(self, n, k):
        if k < 0 or k > n:
            return 0
        return self.f[n] * self.g[k] % MOD * self.g[n - k] % MOD
```

# Java
```java
static final long MOD = 1_000_000_007L;

static long power(long a, long b, long m) {   // m below 2^31
    long result = 1 % m;
    a = Math.floorMod(a, m);
    while (b > 0) {
        if ((b & 1) == 1) result = result * a % m;
        a = a * a % m;
        b >>= 1;
    }
    return result;
}

static long[] extGcd(long a, long b) {
    long x0 = 1, y0 = 0, x1 = 0, y1 = 1;
    while (b != 0) {
        long q = a / b, t = a - q * b;
        a = b; b = t;
        t = x0 - q * x1; x0 = x1; x1 = t;
        t = y0 - q * y1; y0 = y1; y1 = t;
    }
    return new long[] {a, x0, y0};
}

static class Binomials {
    final long[] f, g;

    Binomials(int top) {
        f = new long[top + 1];
        g = new long[top + 1];
        f[0] = 1;
        for (int i = 1; i <= top; i++) f[i] = f[i - 1] * i % MOD;
        g[top] = power(f[top], MOD - 2, MOD);
        for (int i = top; i > 0; i--) g[i - 1] = g[i] * i % MOD;
    }

    long choose(int n, int k) {
        if (k < 0 || k > n) return 0;
        return f[n] * g[k] % MOD * g[n - k] % MOD;
    }
}
```

# C++
```cpp
const long long MOD = 1000000007LL;

long long power(long long a, long long b, long long m) {  // m below 2^31
    long long result = 1 % m;
    a = (a % m + m) % m;
    while (b > 0) {
        if (b & 1) result = result * a % m;
        a = a * a % m;
        b >>= 1;
    }
    return result;
}

long long extGcd(long long a, long long b, long long& x, long long& y) {
    if (b == 0) { x = 1; y = 0; return a; }
    long long x1, y1, g = extGcd(b, a % b, x1, y1);
    x = y1;
    y = x1 - a / b * y1;
    return g;
}

struct Binomials {
    vector<long long> f, g;
    Binomials(int top) : f(top + 1, 1), g(top + 1, 1) {
        for (int i = 1; i <= top; i++) f[i] = f[i - 1] * i % MOD;
        g[top] = power(f[top], MOD - 2, MOD);
        for (int i = top; i > 0; i--) g[i - 1] = g[i] * i % MOD;
    }
    long long choose(int n, int k) const {
        if (k < 0 || k > n) return 0;
        return f[n] * g[k] % MOD * g[n - k] % MOD;
    }
};
```

# Check
```python
import math
assert power(3, 13, 1000) == 3 ** 13 % 1000
assert power(5, 0, 1) == 0
g, x, y = ext_gcd(99, 78)
assert g == 3 and 99 * x + 78 * y == 3
c = Binomials(60)
assert c.choose(5, 2) == 10
assert c.choose(3, 5) == 0
assert c.choose(60, 30) == math.comb(60, 30) % MOD
assert (7 * pow(7, -1, MOD)) % MOD == 1
```

# Variations
- **Inverse**: `pow(a, -1, m)` in Python, a to the p − 2 for a prime p, or x from the extended gcd for any m.
- **Division modulo a prime**: multiply by the inverse of the divisor.
- **Chinese remainder**: x = r₁ + m₁ · t with t = (r₂ − r₁) · m₁⁻¹ mod m₂. The new modulus is m₁ · m₂, if they share no factor.
- **Huge exponent modulo a prime p**: reduce the exponent modulo p − 1, if p does not divide the base.
- **Linear recurrences**: the same squaring with matrices.

# Mistakes
- Using `/` or `//` on reduced values.
- Reducing an exponent modulo m.
- In Java and C++: a negative remainder after a subtraction. Add m, then reduce again.
- In Java and C++: products of three factors without a reduction in between overflow 64 bits.
- Comparing reduced values with < or taking their maximum. Remainders have no meaningful size.

# Edge cases
- m = 1: every result is 0, also the empty product
- Exponent 0
- k > n in a binomial coefficient
- n at least as large as the prime: factorials become 0

# Fails when
- The maximum or minimum of huge numbers is asked for. Compare exact numbers or logarithms, reduce at the end.
- The divisor shares a factor with m. Then no inverse exists. Divide exactly before reducing, or treat prime powers separately.
- m is above 2³¹ in Java or C++. Products need 128 bits.
