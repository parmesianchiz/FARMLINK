# FarmLink Supabase setup

## Current status
The current website still uses browser `localStorage` for accounts, listings, carts, messages, orders, and saved buyer delivery information. The SQL file prepares a cloud schema, but the website is **not yet connected** to Supabase Auth or database queries. It therefore does not yet synchronize automatically between laptops.

## Prepare the cloud database
1. Create a Supabase project.
2. Open **SQL Editor** in the Supabase dashboard.
3. Run the complete contents of `supabase-schema.sql`.
4. Enable email/password authentication.
5. Keep the Project URL and **anon/public key** available for the future website integration.
6. Product images are intended for the `product-images` Storage bucket. Upload paths should start with the farmer's authenticated UUID.

## Included tables
- `profiles`: account name, email, and role.
- `buyer_delivery_profiles`: private saved checkout name, phone number, and delivery address. Row-level security limits access to the owning buyer.
- `products`: farmer listings and stock.
- `orders` and `order_items`: purchases and line items.
- `messages`: buyer/farmer messages.
- `product-images`: public product image bucket with farmer-owned upload paths.

## Finish automatic synchronization
The current app has a local custom account system. To enable cloud sync, the login and signup flow must be migrated to Supabase Auth, then product, order, cart, message, and buyer profile operations must use Supabase queries. That final integration requires the project's URL and anon/public key and testing against the actual project.

Never put the Supabase `service_role` key in browser JavaScript or share it in chat. The anon/public key is intended for client-side use only when row-level security is configured correctly.
