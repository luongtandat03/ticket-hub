import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Mail, PhoneCall } from "lucide-react";
import { z } from "zod";
import SectionHeading from "../components/SectionHeading";
import TextField from "../components/form/TextField";

const EMAIL = "Ticketer@gmail.com";
const PHONE = "+1-235678354";
const ICONS = "/images/pages/icons";
const socials = [
  { name: "Instagram", href: "https://instagram.com", icon: `${ICONS}/instagram.png` },
  { name: "Facebook", href: "https://facebook.com", icon: `${ICONS}/facebook.png` },
  { name: "Telegram", href: "https://telegram.org", icon: `${ICONS}/telegram.png` },
  { name: "LinkedIn", href: "https://linkedin.com", icon: `${ICONS}/linkedin.png` },
];

const contactSchema = z.object({
  name: z.string().trim().min(1, "Please enter your name"),
  email: z.email("Enter a valid email address"),
  phone: z.string().trim().regex(/^$|^[+\d][\d\s().-]{5,}$/, "Enter a valid phone number"),
  message: z.string().trim().min(10, "Please write at least 10 characters"),
});
type ContactValues = z.infer<typeof contactSchema>;

export default function ContactPage() {
  const [opened, setOpened] = useState(false);
  const {
    register: field,
    handleSubmit,
    formState: { errors },
  } = useForm<ContactValues>({
    resolver: zodResolver(contactSchema),
    defaultValues: { name: "", email: "", phone: "", message: "" },
  });

  // shortcut: there is no contact API yet, so Send opens the visitor's email app with the message filled in
  const send = ({ name, email, phone, message }: ContactValues) => {
    const body = `${message}\n\n${name}\n${email}${phone ? `\n${phone}` : ""}`;
    window.location.assign(`mailto:${EMAIL}?subject=${encodeURIComponent(`Message from ${name}`)}&body=${encodeURIComponent(body)}`);
    setOpened(true);
  };

  return (
    <div className="mx-auto max-w-316 px-4 pt-6 pb-24">
      <SectionHeading as="h1" title="Contact Us" subtitle="We’d love to hear from you. contact us here." />

      <div className="mt-23 grid overflow-hidden rounded-2xl md:grid-cols-2">
        <div className="relative text-white">
          <img src="/images/pages/auth/concert.jpg" alt="" className="absolute inset-0 size-full object-cover" />
          <div className="relative flex h-full min-h-100 flex-col px-8 pt-16 pb-12 md:px-24 md:pt-51">
            <h2 className="text-2xl">Contact Info:</h2>
            <a href={`tel:${PHONE}`} className="mt-6 flex items-center gap-2 text-base hover:underline">
              <PhoneCall size={20} strokeWidth={1.5} className="shrink-0" />
              <span>
                <span className="font-medium">Call directly at:</span> {PHONE}
              </span>
            </a>
            <a href={`mailto:${EMAIL}`} className="mt-5 flex items-center gap-2 text-base hover:underline">
              <Mail size={20} strokeWidth={1.5} className="shrink-0" />
              <span>
                <span className="font-medium">Email:</span> {EMAIL}
              </span>
            </a>
            <div className="mt-auto flex justify-center gap-5 pt-16">
              {socials.map((social) => (
                <a key={social.name} href={social.href} target="_blank" rel="noopener noreferrer" aria-label={social.name}>
                  <img src={social.icon} alt="" className="h-6 w-auto" />
                </a>
              ))}
            </div>
          </div>
        </div>

        <div className="bg-paper px-6 py-14 md:px-14 md:py-32">
          <form onSubmit={handleSubmit(send)} noValidate className="mx-auto max-w-124">
            <h2 className="text-2xl text-ink">Get In Touch</h2>
            <p className="mt-2.5 text-base text-body">Feel free to drop us a line below.</p>
            <TextField label="Full Name" {...field("name")} autoComplete="name" error={errors.name?.message} className="mt-6" />
            <TextField label="Email" type="email" {...field("email")} autoComplete="email" error={errors.email?.message} className="mt-6" />
            <TextField label="Phone Number" type="tel" {...field("phone")} autoComplete="tel" error={errors.phone?.message} className="mt-6" />
            <label htmlFor="contact-message" className="mt-6 block text-base text-ink">
              Message
            </label>
            <textarea
              id="contact-message"
              {...field("message")}
              rows={5}
              aria-invalid={!!errors.message}
              className={`mt-2.5 w-full resize-none rounded-xl border bg-white px-4 py-3 text-sm text-ink outline-none focus:border-brand ${
                errors.message ? "border-[#b70404]" : "border-line"
              }`}
            />
            {errors.message && <p className="mt-2 text-sm text-[#b70404]">{errors.message.message}</p>}
            <button className="mt-6 h-12 w-full cursor-pointer rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173]">Send</button>
            {opened && (
              <p role="status" className="mt-3 text-sm text-body">
                Your email app opened with the message ready to send. If nothing happened, write to {EMAIL}.
              </p>
            )}
          </form>
        </div>
      </div>
    </div>
  );
}
