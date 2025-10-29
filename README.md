# Catalogue.java
Approach
Read the JSON input (from a file or standard input).

Parse the data to extract:

k: the number of shares required.

Each share:

x = key (integer)

y = value (converted from its given base).

Sort shares by their x value and take the first k of them.

Apply Lagrange Interpolation to compute the value of the polynomial at x = 0.

Print the constant term (f(0)).
