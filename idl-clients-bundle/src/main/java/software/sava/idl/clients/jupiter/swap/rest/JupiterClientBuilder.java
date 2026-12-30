package software.sava.idl.clients.jupiter.swap.rest;

/// The base of every Jupiter REST client builder. The API key is optional: a client built without one sends no
/// `x-api-key` header, and Jupiter serves its requests as keyless.
public abstract class JupiterClientBuilder<C> extends ApiKeyClientBuilder<C> {

  /// Optional. Leading and trailing whitespace is removed ([String#strip()]), so a key read from a file that ends in a
  /// newline works, and what remains is sent as `x-api-key`. A null, empty or blank key counts as none, and without
  /// one requests are keyless: Jupiter serves them at its keyless limit of 0.5 requests per second instead of
  /// rejecting them. An invalid or unknown key is rejected with 401, and a key whose permissions exclude the endpoint
  /// with 403.
  ///
  /// @throws IllegalArgumentException if the stripped key holds a character an HTTP header value cannot carry: one
  /// below U+0020 other than tab, DEL (U+007F), or one above U+00FF. The message names the character's code point and
  /// its index in `apiKey`, and never contains the key. The builder keeps the key it held before.
  @Override
  public JupiterClientBuilder<C> apiKey(final String apiKey) {
    super.apiKey(apiKey);
    return this;
  }
}
