# RIZQEN CONNECT

A nationwide business networking app for business owners, entrepreneurs, investors, suppliers, distributors and customers.

## Product direction
- Personal accounts with business profiles
- Business-focused social feed and following
- Discover businesses across Nigeria
- Business marketplace for products and services
- Private messaging and business communities
- Business opportunities, trust and verification features

## Current milestone: Android UI foundation
This first replacement milestone establishes the native Android app shell, navigation, visual design, sample feed content, business discovery preview, marketplace preview, messaging preview, and light/dark appearance.

**Important:** This milestone is a UI prototype. It does not yet include live registration, a production backend, persistent user data, real-time messaging, uploads, payments, or calls. Those require separately implemented and tested backend services and integrations.

## Build
The GitHub Actions workflow builds a debug APK with Gradle. Install test builds only on devices you control.

## Planned implementation order
1. Backend foundation, authentication and PostgreSQL data model.
2. Personal and business profiles.
3. Live feed, posts, following and discovery.
4. Secure real-time messaging and notifications.
5. Marketplace listings and buyer/seller inquiries.
6. Opportunities, groups, moderation and administration.
7. Optional payments, calls and premium services.

## Privacy and safety
Collect only necessary information, protect passwords with secure hashing, use HTTPS, enforce server-side authorization, provide account controls, and do not sell private user data.
