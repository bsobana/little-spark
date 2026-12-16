import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

interface InformationContent {
  eyebrow: string;
  title: string;
  intro: string;
  paragraphs?: string[];
  bullets?: string[];
  closing?: string;
  details?: Array<{ label: string; value: string }>;
  faqs?: Array<{ question: string; answer: string }>;
}

@Component({
  selector: 'app-information-page',
  standalone: false,
  templateUrl: './information-page.component.html',
  styleUrls: ['./information-page.component.scss']
})
export class InformationPageComponent implements OnInit {
  content!: InformationContent;

  constructor(private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.route.url.subscribe(() => {
      const page = this.route.snapshot.routeConfig?.path || '';
      this.content = this.pages[page];
    });
  }

  private readonly pages: Record<string, InformationContent> = {
    'our-story': {
      eyebrow: 'THE LITTLE SPARK STORY',
      title: 'Our Story',
      intro: 'Every Little Spark Tells a Story.',
      paragraphs: [
        'At Little Spark, we believe every little detail makes a big difference. Our passion is to bring you beautiful, stylish, and affordable earrings that make you feel confident and special.',
        'Every piece is chosen with love to add a little sparkle to your everyday moments.'
      ],
      closing: 'Because the smallest details often create the brightest memories.'
    },
    journal: {
      eyebrow: 'THE LITTLE SPARK JOURNAL',
      title: 'Journal',
      intro: 'A little inspiration for every look.',
      paragraphs: [
        'Explore the Little Spark Journal for jewellery inspiration, styling tips, latest trends, and ideas to make every outfit shine.',
        'Discover new ways to express your personality through beautiful earrings—from effortless everyday pairs to statement pieces for celebrations.'
      ],
      closing: 'Style it your way. Wear it with confidence.'
    },
    'care-guide': {
      eyebrow: 'JEWELLERY CARE',
      title: 'Care Guide',
      intro: 'Keep your Little Spark earrings looking beautiful with a little extra care.',
      bullets: [
        'Avoid direct contact with perfumes and chemicals.',
        'Keep away from water and moisture.',
        'Store in a dry jewellery box or pouch.',
        'Clean gently using a soft, dry cloth.',
        'Remove before swimming, bathing, or exercising.'
      ],
      closing: 'A little care keeps your sparkle shining longer.'
    },
    'privacy-policy': {
      eyebrow: 'YOUR PRIVACY MATTERS',
      title: 'Privacy Policy',
      intro: 'At Little Spark, your privacy matters to us.',
      paragraphs: [
        'We respect your personal information and are committed to keeping your details safe and secure.',
        'Any information collected during your shopping experience is used only to process orders, provide customer support, and improve our services.'
      ],
      closing: 'We never sell your personal information.'
    },
    'shipping-delivery': {
      eyebrow: 'SHIPPING & DELIVERY',
      title: 'Shipping & Delivery',
      intro: 'At Little Spark, we carefully pack every order with love and deliver it to your doorstep.',
      bullets: [
        'Orders are usually processed within 1–3 business days.',
        'Delivery timelines depend on your location.',
        'Tracking details will be shared once your order is shipped.',
        'Delivery delays may occur due to unforeseen circumstances.',
        'Please ensure your shipping address and contact details are correct.'
      ],
      closing: 'Every parcel is packed with care and a little sparkle.'
    },
    'returns-exchange': {
      eyebrow: 'RETURNS & EXCHANGE',
      title: 'Returns & Exchange',
      intro: 'Your happiness matters to us! If you are not completely satisfied with your purchase, please review our return and exchange guidelines.',
      bullets: [
        'Return or exchange requests must be raised within 7 days of delivery.',
        'Products must be unused and returned in their original packaging.',
        'Damaged or incorrect products should be reported with product photos.',
        'Items showing signs of wear or damage caused after delivery may not be eligible.',
        'Refunds, where applicable, will be processed after inspection.'
      ],
      closing: 'Please customize these terms according to your actual business policy.'
    },
    'contact-us': {
      eyebrow: 'WE ARE HERE TO HELP',
      title: 'Contact Us',
      intro: 'Have a question or need assistance? We would love to hear from you!',
      details: [
        { label: 'Email', value: 'support@littlespark.com' },
        { label: 'Phone', value: '+91 XXXXXXXXXX' },
        { label: 'Business Hours', value: 'Monday – Saturday, 10 AM – 6 PM' }
      ],
      closing: 'Our team will be happy to help!'
    },
    faqs: {
      eyebrow: 'FREQUENTLY ASKED QUESTIONS',
      title: 'FAQs',
      intro: 'Quick answers to help you shop with confidence.',
      faqs: [
        {
          question: 'How can I place an order?',
          answer: 'Browse our collection, select your favourite earrings, add them to your cart, and proceed to checkout.'
        },
        {
          question: 'Do you offer Cash on Delivery?',
          answer: 'Available payment methods will be displayed during checkout.'
        },
        {
          question: 'How can I track my order?',
          answer: 'Once your order is shipped, you will receive tracking details through your registered contact information.'
        },
        {
          question: 'Can I cancel my order?',
          answer: 'Please contact our support team as soon as possible to request cancellation before the order is shipped.'
        },
        {
          question: 'Are the earrings suitable for everyday wear?',
          answer: 'Yes! Our collection includes beautiful designs suitable for everyday styling as well as special occasions.'
        },
        {
          question: 'How should I care for my earrings?',
          answer: 'Keep them away from water, perfumes, and chemicals. Store them in a dry jewellery box.'
        }
      ],
      closing: 'Still have a question? Contact our support team.'
    }
  };
}
