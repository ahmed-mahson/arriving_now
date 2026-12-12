# ربط Supabase

المشروع المطلوب: `fndyygmbwutomxxnbjly`  
اللوحة: https://supabase.com/dashboard/project/fndyygmbwutomxxnbjly

## ما الذي يحتاج مفاتيح؟

الوصول إلى مشروع Supabase يتطلب مفاتيح المشروع (Project URL + anon key + service role key) أو صلاحية دخول للوحة. هذه المفاتيح غير متوفرة داخل المستودع، ولهذا فإن التطبيق الحالي يعمل ببيانات تجريبية محلية، وشاشة الإدارة تفتح اللوحة في المتصفح فقط.

## خطوات التفعيل

1. من لوحة Supabase افتح **SQL Editor** وشغّل الملف `schema.sql`.
2. من **Authentication > Users** أنشئ حساب مدير النظام (هاتف `+967771421919` أو بريد)، ثم:
   ```sql
   update public.profiles
   set role = 'admin', approved = true, full_name = 'احمد محسون'
   where phone = '+967771421919';
   ```
3. من **Authentication > Providers** فعّل تسجيل الدخول برقم الهاتف (SMS) أو البريد.
4. أضف `SUPABASE_URL` و`SUPABASE_ANON_KEY` إلى إعدادات التطبيق عند ربطه (لم تُضف بعد).
5. حساب المطور/الدعم: `734840710`، واتساب `771421919`.

> ملاحظة: كلمة مرور الأدمن التجريبية في التطبيق الحالي تُستخدم للدخول المحلي فقط. في Supabase لا تُخزّن كلمات المرور نصًا صريحًا؛ تُدار عبر Supabase Auth.
